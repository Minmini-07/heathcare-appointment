package com.minunthinkable.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.minunthinkable.backend.entity.Appointment;

public class AppointmentResponse {

    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String chiefComplaint;
    private String patientNotes;
    private String doctorNotes;

    public AppointmentResponse(Appointment appointment) {
        this.id = appointment.getId();
        this.patientId = appointment.getPatient().getId();
        this.doctorId = appointment.getDoctor().getId();
        this.startTime = appointment.getStartTime();
        this.endTime = appointment.getEndTime();
        this.status = appointment.getStatus();
        this.chiefComplaint = appointment.getChiefComplaint();
        this.patientNotes = appointment.getPatientNotes();
        this.doctorNotes = appointment.getDoctorNotes();
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public String getChiefComplaint() {
        return chiefComplaint;
    }

    public String getPatientNotes() {
        return patientNotes;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }
}