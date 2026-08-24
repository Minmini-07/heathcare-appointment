package com.minunthinkable.backend.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.AiPrevisitBrief;
import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.AiPrevisitBriefRepository;
import com.minunthinkable.backend.repository.AppointmentRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional
public class AiPrevisitService {

    private final AiPrevisitBriefRepository briefRepository;

    private final AppointmentRepository appointmentRepository;

    private final ObjectMapper objectMapper;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    public AiPrevisitService(
            AiPrevisitBriefRepository briefRepository,
            AppointmentRepository appointmentRepository,
            ObjectMapper objectMapper
    ) {
        this.briefRepository = briefRepository;
        this.appointmentRepository = appointmentRepository;
        this.objectMapper = objectMapper;
    }

    public AiPrevisitBrief generate(
            UUID appointmentId
    ) {

        Appointment appointment =
                appointmentRepository.findById(
                        appointmentId
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Appointment not found: "
                                        + appointmentId
                        )
                );

        AiPrevisitBrief brief =
                briefRepository
                        .findByAppointmentId(
                                appointmentId
                        )
                        .orElseGet(
                                AiPrevisitBrief::new
                        );

        brief.setAppointment(appointment);

        brief.setChiefComplaint(
                appointment.getChiefComplaint()
        );

        brief.setGeneratedAt(
                LocalDateTime.now()
        );

        String apiKey =
                System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {

            brief.setGenerationStatus(
                    "FAILED"
            );

            brief.setErrorMessage(
                    "GEMINI_API_KEY is not configured."
            );

            return briefRepository.save(brief);
        }

        try {

            String prompt =
                    buildPrompt(appointment);

            Map<String, Object> textPart =
                    Map.of(
                            "text",
                            prompt
                    );

            Map<String, Object> content =
                    Map.of(
                            "parts",
                            List.of(textPart)
                    );

            Map<String, Object> requestBody =
                    Map.of(
                            "contents",
                            List.of(content)
                    );

            String requestJson =
                    objectMapper.writeValueAsString(
                            requestBody
                    );

            /*
             * IMPORTANT:
             * This URL must NOT contain Markdown.
             */
            String url =
                    "https://generativelanguage.googleapis.com/"
                            + "v1beta/models/"
                            + "gemini-3.6-flash:"
                            + "generateContent?key="
                            + apiKey;

            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(
                                    URI.create(url)
                            )
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest
                                            .BodyPublishers
                                            .ofString(
                                                    requestJson
                                            )
                            )
                            .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse
                                    .BodyHandlers
                                    .ofString()
                    );

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new IllegalStateException(
                        "Gemini request failed with status "
                                + response.statusCode()
                                + ": "
                                + response.body()
                );
            }

            JsonNode root =
                    objectMapper.readTree(
                            response.body()
                    );

            String contentText =
                    root.path("candidates")
                            .path(0)
                            .path("content")
                            .path("parts")
                            .path(0)
                            .path("text")
                            .asText();

            if (contentText == null ||
                    contentText.isBlank()) {

                throw new IllegalStateException(
                        "Gemini returned an empty response."
                );
            }

            JsonNode aiResult =
                    objectMapper.readTree(
                            cleanJson(contentText)
                    );

            String urgency =
                    aiResult
                            .path("urgency")
                            .asText("MEDIUM")
                            .toUpperCase();

            if (!urgency.equals("LOW") &&
                    !urgency.equals("MEDIUM") &&
                    !urgency.equals("HIGH")) {

                urgency = "MEDIUM";
            }

            brief.setUrgency(urgency);

            JsonNode questions =
                    aiResult.path(
                            "suggestedQuestions"
                    );

            if (!questions.isArray()) {

                questions =
                        objectMapper.createArrayNode();
            }

            brief.setSuggestedQuestions(
                    objectMapper.writeValueAsString(
                            questions
                    )
            );

            brief.setGenerationStatus(
                    "SUCCESS"
            );

            brief.setErrorMessage(null);

        } catch (Exception exception) {

            brief.setGenerationStatus(
                    "FAILED"
            );

            brief.setErrorMessage(
                    exception.getMessage()
            );
        }

        return briefRepository.save(brief);
    }

    @Transactional(readOnly = true)
    public AiPrevisitBrief getBrief(
            UUID appointmentId
    ) {

        return briefRepository
                .findByAppointmentId(
                        appointmentId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pre-visit brief not found."
                        )
                );
    }

    private String buildPrompt(
            Appointment appointment
    ) {

        String complaint =
                appointment.getChiefComplaint();

        if (complaint == null) {
            complaint = "";
        }

        String notes =
                appointment.getPatientNotes();

        if (notes == null) {
            notes = "";
        }

        return """
                You are an AI assistant supporting a
                healthcare professional before a patient
                consultation.

                Do not diagnose the patient.

                Analyze only the information supplied
                by the patient.

                Return JSON only.

                Required format:

                {
                  "urgency": "LOW | MEDIUM | HIGH",
                  "suggestedQuestions": [
                    "question 1",
                    "question 2",
                    "question 3"
                  ]
                }

                Urgency is a triage-support indicator,
                NOT a diagnosis.

                Patient chief complaint:
                %s

                Patient notes:
                %s

                Keep suggested questions concise and
                useful to the doctor during the visit.
                """.formatted(
                complaint,
                notes
        );
    }

    private String cleanJson(
            String content
    ) {

        String cleaned =
                content.trim();

        if (cleaned.startsWith("```")) {

            cleaned =
                    cleaned.replaceFirst(
                            "^```json\\s*",
                            ""
                    );

            cleaned =
                    cleaned.replaceFirst(
                            "^```\\s*",
                            ""
                    );

            cleaned =
                    cleaned.replaceFirst(
                            "\\s*```$",
                            ""
                    );
        }

        return cleaned.trim();
    }
}