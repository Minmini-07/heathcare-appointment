package com.minunthinkable.backend.dto;

import java.time.LocalTime;
import java.util.UUID;

import com.minunthinkable.backend.entity.DoctorAvailability;

public class AvailabilityResponse {

    private UUID id;
    private UUID doctorId;
    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean active;

    public AvailabilityResponse(DoctorAvailability availability) {
        this.id = availability.getId();
        this.doctorId = availability.getDoctor().getId();
        this.dayOfWeek = availability.getDayOfWeek();
        this.startTime = availability.getStartTime();
        this.endTime = availability.getEndTime();
        this.active = availability.isActive();
    }

    public UUID getId() {
        return id;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isActive() {
        return active;
    }
}