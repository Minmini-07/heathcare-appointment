package com.minunthinkable.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.minunthinkable.backend.entity.Notification;

public class NotificationResponse {

    private UUID id;
    private UUID appointmentId;
    private String type;
    private String recipient;
    private String subject;
    private String payload;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    public NotificationResponse(Notification notification) {

        this.id =
                notification.getId();

        this.appointmentId =
                notification.getAppointment() != null
                        ? notification.getAppointment().getId()
                        : null;

        this.type =
                notification.getType();

        this.recipient =
                notification.getRecipient();

        this.subject =
                notification.getSubject();

        this.payload =
                notification.getPayload();

        this.status =
                notification.getStatus();

        this.createdAt =
                notification.getCreatedAt();

        this.sentAt =
                notification.getSentAt();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public String getType() {
        return type;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getPayload() {
        return payload;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
