package com.minunthinkable.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.minunthinkable.backend.entity.AiPrevisitBrief;

public class AiPrevisitBriefResponse {

    private UUID id;
    private UUID appointmentId;
    private String urgency;
    private String chiefComplaint;
    private String suggestedQuestions;
    private LocalDateTime generatedAt;
    private String generationStatus;
    private String errorMessage;

    public AiPrevisitBriefResponse(
            AiPrevisitBrief brief
    ) {
        this.id = brief.getId();

        this.appointmentId =
                brief.getAppointment().getId();

        this.urgency =
                brief.getUrgency();

        this.chiefComplaint =
                brief.getChiefComplaint();

        this.suggestedQuestions =
                brief.getSuggestedQuestions();

        this.generatedAt =
                brief.getGeneratedAt();

        this.generationStatus =
                brief.getGenerationStatus();

        this.errorMessage =
                brief.getErrorMessage();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public String getUrgency() {
        return urgency;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public String getSuggestedQuestions() {
        return suggestedQuestions;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String getGenerationStatus() {
        return generationStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}