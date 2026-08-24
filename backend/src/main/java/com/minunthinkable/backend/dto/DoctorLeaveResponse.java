package com.minunthinkable.backend.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.minunthinkable.backend.entity.DoctorLeave;

public class DoctorLeaveResponse {

    private UUID id;
    private UUID doctorId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;

    public DoctorLeaveResponse(DoctorLeave leave) {
        this.id = leave.getId();
        this.doctorId = leave.getDoctor().getId();
        this.startDate = leave.getStartDate();
        this.endDate = leave.getEndDate();
        this.reason = leave.getReason();
    }

    public UUID getId() {
        return id;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }
}