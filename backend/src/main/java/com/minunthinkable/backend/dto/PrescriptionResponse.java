package com.minunthinkable.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.minunthinkable.backend.entity.Prescription;

public class PrescriptionResponse {

    private UUID id;
    private UUID appointmentId;
    private String prescriptionText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PrescriptionResponse(
            Prescription prescription
    ) {
        this.id =
                prescription.getId();

        this.appointmentId =
                prescription
                        .getAppointment()
                        .getId();

        this.prescriptionText =
                prescription
                        .getPrescriptionText();

        this.createdAt =
                prescription
                        .getCreatedAt();

        this.updatedAt =
                prescription
                        .getUpdatedAt();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public String getPrescriptionText() {
        return prescriptionText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}