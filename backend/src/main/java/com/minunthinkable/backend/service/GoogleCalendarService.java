package com.minunthinkable.backend.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;
import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.GoogleCalendarCredential;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.repository.GoogleCalendarCredentialRepository;
import com.minunthinkable.backend.repository.UserRepository;

@Service
@Transactional
public class GoogleCalendarService {

    private static final GsonFactory JSON_FACTORY =
            GsonFactory.getDefaultInstance();

    private final GoogleCalendarCredentialRepository credentialRepository;
    private final UserRepository userRepository;

    @Value("${google.calendar.client-id:}")
    private String clientId;

    @Value("${google.calendar.client-secret:}")
    private String clientSecret;

    @Value("${google.calendar.redirect-uri:http://localhost:8085/api/calendar/oauth/callback}")
    private String redirectUri;

    public GoogleCalendarService(
            GoogleCalendarCredentialRepository credentialRepository,
            UserRepository userRepository
    ) {
        this.credentialRepository = credentialRepository;
        this.userRepository = userRepository;
    }

    private GoogleAuthorizationCodeFlow createFlow()
            throws Exception {

        GoogleClientSecrets.Details details =
                new GoogleClientSecrets.Details();

        details.setClientId(clientId);
        details.setClientSecret(clientSecret);

        GoogleClientSecrets clientSecrets =
                new GoogleClientSecrets()
                        .setInstalled(details);

        NetHttpTransport transport =
                GoogleNetHttpTransport.newTrustedTransport();

        return new GoogleAuthorizationCodeFlow.Builder(
                transport,
                JSON_FACTORY,
                clientSecrets,
                Collections.singleton(
                        CalendarScopes.CALENDAR
                )
        )
                .setAccessType("offline")
                .build();
    }

    public String getAuthorizationUrl(UUID userId)
            throws Exception {

        if (clientId == null ||
                clientId.isBlank() ||
                clientSecret == null ||
                clientSecret.isBlank()) {

            throw new IllegalStateException(
                    "Google Calendar credentials are not configured."
            );
        }

        GoogleAuthorizationCodeFlow flow =
                createFlow();

        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(userId.toString())
                .build();
    }

    public void handleCallback(
            String code,
            UUID userId
    ) throws Exception {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User not found"
                                )
                        );

        GoogleAuthorizationCodeFlow flow =
                createFlow();

        GoogleTokenResponse tokenResponse =
                flow.newTokenRequest(code)
                        .setRedirectUri(redirectUri)
                        .execute();

        GoogleCalendarCredential credential =
                credentialRepository
                        .findByUserId(userId)
                        .orElseGet(
                                GoogleCalendarCredential::new
                        );

        credential.setUser(user);

        credential.setAccessToken(
                tokenResponse.getAccessToken()
        );

        if (tokenResponse.getRefreshToken() != null) {
            credential.setRefreshToken(
                    tokenResponse.getRefreshToken()
            );
        }

        if (tokenResponse.getExpiresInSeconds() != null) {
            credential.setTokenExpiry(
                    LocalDateTime.now()
                            .plusSeconds(
                                    tokenResponse
                                            .getExpiresInSeconds()
                            )
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (credential.getCreatedAt() == null) {
            credential.setCreatedAt(now);
        }

        credential.setUpdatedAt(now);

        credentialRepository.save(credential);
    }

    public Credential getCredential(UUID userId)
            throws Exception {

        GoogleCalendarCredential stored =
                credentialRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Google Calendar is not connected."
                                )
                        );

        GoogleAuthorizationCodeFlow flow =
                createFlow();

        return flow.createAndStoreCredential(
                new GoogleTokenResponse()
                        .setAccessToken(
                                stored.getAccessToken()
                        )
                        .setRefreshToken(
                                stored.getRefreshToken()
                        ),
                userId.toString()
        );
    }

    private Calendar getCalendar(UUID userId)
            throws Exception {

        return new Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                getCredential(userId)
        )
                .setApplicationName("CareSync")
                .build();
    }

    private EventDateTime eventDateTime(
            LocalDateTime time
    ) {

        long millis =
                time.toInstant(
                        ZoneOffset.UTC
                ).toEpochMilli();

        return new EventDateTime()
                .setDateTime(
                        new com.google.api.client.util.DateTime(
                                millis
                        )
                )
                .setTimeZone("UTC");
    }

    private Event findAppointmentEvent(
            Calendar calendar,
            UUID appointmentId
    ) throws Exception {

        Events events =
                calendar.events()
                        .list("primary")
                        .setPrivateExtendedProperty(
                                Collections.singletonList(
                                        "appointmentId=" +
                                                appointmentId
                                )
                        )
                        .execute();

        if (events.getItems() == null ||
                events.getItems().isEmpty()) {

            return null;
        }

        return events.getItems().get(0);
    }

    public void createAppointmentEvent(
            UUID patientUserId,
            Appointment appointment
    ) {

        try {

            Calendar calendar =
                    getCalendar(patientUserId);

            String doctorName =
                    "Dr. "
                    + appointment
                            .getDoctor()
                            .getUser()
                            .getFirstName()
                    + " "
                    + appointment
                            .getDoctor()
                            .getUser()
                            .getLastName();

            String summary =
                    "Doctor Appointment - "
                    + doctorName;

            StringBuilder description =
                    new StringBuilder();

            description.append(
                    "Doctor: "
            );

            description.append(
                    doctorName
            );

            if (appointment.getChiefComplaint() != null &&
                    !appointment
                            .getChiefComplaint()
                            .isBlank()) {

                description.append(
                        "\nChief Complaint: "
                );

                description.append(
                        appointment
                                .getChiefComplaint()
                );
            }

            if (appointment.getPatientNotes() != null &&
                    !appointment
                            .getPatientNotes()
                            .isBlank()) {

                description.append(
                        "\nPatient Notes: "
                );

                description.append(
                        appointment
                                .getPatientNotes()
                );
            }

            Event event =
                    new Event()
                            .setSummary(summary)
                            .setDescription(
                                    description.toString()
                            )
                            .setStart(
                                    eventDateTime(
                                            appointment
                                                    .getStartTime()
                                    )
                            )
                            .setEnd(
                                    eventDateTime(
                                            appointment
                                                    .getEndTime()
                                    )
                            );

            event.setExtendedProperties(
                    new Event.ExtendedProperties()
                            .setPrivate(
                                    java.util.Map.of(
                                            "appointmentId",
                                            appointment
                                                    .getId()
                                                    .toString()
                                    )
                            )
            );

            calendar.events()
                    .insert(
                            "primary",
                            event
                    )
                    .execute();

            System.out.println(
                    "GOOGLE CALENDAR -> Event created"
            );

        } catch (Exception exception) {

            System.out.println(
                    "GOOGLE CALENDAR -> Failed to create event: "
                            + exception.getMessage()
            );
        }
    }

    public void updateAppointmentEvent(
            UUID patientUserId,
            Appointment appointment
    ) {

        try {

            Calendar calendar =
                    getCalendar(patientUserId);

            Event event =
                    findAppointmentEvent(
                            calendar,
                            appointment.getId()
                    );

            if (event == null) {
                System.out.println(
                        "GOOGLE CALENDAR -> Event not found for update"
                );
                return;
            }

            event.setStart(
                    eventDateTime(
                            appointment.getStartTime()
                    )
            );

            event.setEnd(
                    eventDateTime(
                            appointment.getEndTime()
                    )
            );

            calendar.events()
                    .update(
                            "primary",
                            event.getId(),
                            event
                    )
                    .execute();

            System.out.println(
                    "GOOGLE CALENDAR -> Event updated"
            );

        } catch (Exception exception) {

            System.out.println(
                    "GOOGLE CALENDAR -> Failed to update event: "
                            + exception.getMessage()
            );
        }
    }

    public void deleteAppointmentEvent(
            UUID patientUserId,
            UUID appointmentId
    ) {

        try {

            Calendar calendar =
                    getCalendar(patientUserId);

            Event event =
                    findAppointmentEvent(
                            calendar,
                            appointmentId
                    );

            if (event == null) {
                System.out.println(
                        "GOOGLE CALENDAR -> Event not found for deletion"
                );
                return;
            }

            calendar.events()
                    .delete(
                            "primary",
                            event.getId()
                    )
                    .execute();

            System.out.println(
                    "GOOGLE CALENDAR -> Event deleted"
            );

        } catch (Exception exception) {

            System.out.println(
                    "GOOGLE CALENDAR -> Failed to delete event: "
                            + exception.getMessage()
            );
        }
    }
}


