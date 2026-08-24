package com.minunthinkable.backend.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public class RescheduleAppointmentRequest {

    @NotNull
    private LocalDateTime startTime;

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
}