package com.minunthinkable.backend.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.minunthinkable.backend.exception.ResourceNotFoundException;

@Service
@Transactional
public class AiPostvisitService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final AppointmentService appointmentService;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    public AiPostvisitService(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper,
            AppointmentService appointmentService
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.appointmentService = appointmentService;
    }


    public Map<String, Object> generate(
            UUID appointmentId,
            UUID doctorUserId,
            String notes,
            String prescription
    ) {

        String apiKey =
                System.getenv("GEMINI_API_KEY");

        if (
                apiKey == null ||
                apiKey.isBlank()
        ) {

            return saveFailure(
                    appointmentId,
                    "GEMINI_API_KEY is not configured."
            );

        }


        try {

            /*
             * Build the prompt.
             */

            String prompt = """
                    You are assisting a healthcare professional.

                    Create a simple, patient-friendly
                    post-visit summary from the doctor's
                    clinical notes and prescription.

                    Do NOT diagnose the patient.
                    Do NOT invent medical information.
                    Do NOT add medicines that are not provided.

                    Return ONLY valid JSON.

                    Required JSON format:

                    {
                      "summary": "A simple explanation of the visit",
                      "followUpSteps": [
                        "Follow-up step 1",
                        "Follow-up step 2",
                        "Follow-up step 3"
                      ]
                    }

                    Doctor's clinical notes:
                    %s

                    Prescription:
                    %s
                    """.formatted(
                    notes == null
                            ? ""
                            : notes,
                    prescription == null
                            ? ""
                            : prescription
            );


            /*
             * Build Gemini request body.
             */

            Map<String, Object> requestBody =
                    Map.of(
                            "contents",
                            List.of(
                                    Map.of(
                                            "parts",
                                            List.of(
                                                    Map.of(
                                                            "text",
                                                            prompt
                                                    )
                                            )
                                    )
                            )
                    );


            String requestJson =
                    objectMapper.writeValueAsString(
                            requestBody
                    );


            /*
             * Gemini API.
             *
             * Keep this model consistent with
             * the working pre-visit implementation.
             */

            String url =
                    "https://generativelanguage.googleapis.com/"
                    + "v1beta/models/gemini-3.6-flash:"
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
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );


            /*
             * Check Gemini response.
             */

            if (
                    response.statusCode() < 200 ||
                    response.statusCode() >= 300
            ) {

                return saveFailure(
                        appointmentId,
                        "Gemini request failed. HTTP status: "
                                + response.statusCode()
                                + ". Response: "
                                + response.body()
                );

            }


            /*
             * Parse Gemini response using Jackson.
             */

            JsonNode root =
                    objectMapper.readTree(
                            response.body()
                    );


            JsonNode candidates =
                    root.path("candidates");


            if (
                    !candidates.isArray() ||
                    candidates.isEmpty()
            ) {

                return saveFailure(
                        appointmentId,
                        "Gemini returned no candidates."
                );

            }


            JsonNode parts =
                    candidates
                            .get(0)
                            .path("content")
                            .path("parts");


            if (
                    !parts.isArray() ||
                    parts.isEmpty()
            ) {

                return saveFailure(
                        appointmentId,
                        "Gemini returned no content."
                );

            }


            String generatedText =
                    parts
                            .get(0)
                            .path("text")
                            .asText();


            /*
             * Gemini sometimes returns:
             *
             * ```json
             * {...}
             * ```
             *
             * Remove markdown fences before parsing.
             */

            String cleanJson =
                    cleanJson(
                            generatedText
                    );


            /*
             * Parse the generated JSON.
             */

            JsonNode result =
                    objectMapper.readTree(
                            cleanJson
                    );


            String summary =
                    result
                            .path("summary")
                            .asText("");


            JsonNode followUpSteps =
                    result.path(
                            "followUpSteps"
                    );


            /*
             * Ensure followUpSteps is always an array.
             */

            if (
                    !followUpSteps.isArray()
            ) {

                followUpSteps =
                        objectMapper
                                .createArrayNode();

            }


            /*
             * Convert the Jackson node into a
             * JSON string.
             *
             * PostgreSQL will receive this as
             * JSONB using ?::jsonb below.
             */

            String followUpStepsJson =
                    objectMapper.writeValueAsString(
                            followUpSteps
                    );


            /*
             * Save successful result.
             *
             * IMPORTANT:
             *
             * ?::jsonb converts the string into
             * PostgreSQL JSONB instead of VARCHAR.
             */

            jdbcTemplate.update(
                    """
                    INSERT INTO ai_postvisit_summaries
                    (
                        appointment_id,
                        summary,
                        follow_up_steps,
                        generated_at,
                        generation_status,
                        error_message
                    )
                    VALUES
                    (
                        ?,
                        ?,
                        ?::jsonb,
                        ?,
                        'SUCCESS',
                        NULL
                    )
                    ON CONFLICT (appointment_id)
                    DO UPDATE SET
                        summary = EXCLUDED.summary,
                        follow_up_steps =
                            EXCLUDED.follow_up_steps,
                        generated_at =
                            EXCLUDED.generated_at,
                        generation_status =
                            'SUCCESS',
                        error_message = NULL
                    """,
                    appointmentId,
                    summary,
                    followUpStepsJson,
                    LocalDateTime.now()
            );

            appointmentService.completeAppointment(
                    appointmentId,
                    doctorUserId
            );

            


            /*
             * Return response to controller/frontend.
             */

            return Map.of(
                    "appointmentId",
                    appointmentId,

                    "summary",
                    summary,

                    "followUpSteps",
                    followUpSteps,

                    "generationStatus",
                    "SUCCESS"
            );


        } catch (Exception exception) {

            return saveFailure(
                    appointmentId,
                    exception.getMessage()
            );

        }

    }


    public Map<String, Object> get(
            UUID appointmentId
    ) {

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(
                        """
                        SELECT
                            appointment_id,
                            summary,
                            follow_up_steps,
                            generated_at,
                            generation_status,
                            error_message
                        FROM ai_postvisit_summaries
                        WHERE appointment_id = ?
                        """,
                        appointmentId
                );


        if (rows.isEmpty()) {

            throw new ResourceNotFoundException(
                    "Post-visit summary not found."
            );

        }


        Map<String, Object> row =
                rows.get(0);


        /*
         * PostgreSQL/JDBC can return JSONB as
         * a PGobject/string depending on driver.
         *
         * Convert follow_up_steps back into
         * an actual JSON object/array for the API.
         */

        Object rawSteps =
                row.get("follow_up_steps");


        if (rawSteps != null) {

            try {

                String json =
                        rawSteps.toString();

                JsonNode parsed =
                        objectMapper.readTree(
                                json
                        );

                row.put(
                        "followUpSteps",
                        parsed
                );

            } catch (Exception ignored) {

                row.put(
                        "followUpSteps",
                        objectMapper
                                .createArrayNode()
                );

            }

        } else {

            row.put(
                    "followUpSteps",
                    objectMapper
                            .createArrayNode()
            );

        }


        return row;

    }


    private Map<String, Object> saveFailure(
            UUID appointmentId,
            String error
    ) {

        String errorMessage =
                error == null ||
                error.isBlank()
                        ? "Unknown error."
                        : error;


        try {

            jdbcTemplate.update(
                    """
                    INSERT INTO ai_postvisit_summaries
                    (
                        appointment_id,
                        summary,
                        follow_up_steps,
                        generated_at,
                        generation_status,
                        error_message
                    )
                    VALUES
                    (
                        ?,
                        NULL,
                        '[]'::jsonb,
                        ?,
                        'FAILED',
                        ?
                    )
                    ON CONFLICT (appointment_id)
                    DO UPDATE SET
                        generated_at =
                            EXCLUDED.generated_at,
                        generation_status =
                            'FAILED',
                        error_message =
                            EXCLUDED.error_message
                    """,
                    appointmentId,
                    LocalDateTime.now(),
                    errorMessage
            );

        } catch (Exception databaseException) {

            /*
             * Don't hide the original AI error
             * if saving the failure itself fails.
             */

            errorMessage =
                    errorMessage
                            + " | Failed to save error: "
                            + databaseException
                                    .getMessage();

        }


        return Map.of(
                "appointmentId",
                appointmentId,

                "generationStatus",
                "FAILED",

                "errorMessage",
                errorMessage
        );

    }


    private String cleanJson(
            String text
    ) {

        if (text == null) {
            return "{}";
        }


        String result =
                text.trim();


        /*
         * Remove ```json ... ```
         */

        if (
                result.startsWith("```json")
        ) {

            result =
                    result.substring(
                            7
                    );

            int closingFence =
                    result.lastIndexOf(
                            "```"
                    );

            if (closingFence >= 0) {

                result =
                        result.substring(
                                0,
                                closingFence
                        );

            }

        } else if (
                result.startsWith("```")
        ) {

            result =
                    result.substring(
                            3
                    );

            int closingFence =
                    result.lastIndexOf(
                            "```"
                    );

            if (closingFence >= 0) {

                result =
                        result.substring(
                                0,
                                closingFence
                        );

            }

        }


        return result.trim();

    }

}




