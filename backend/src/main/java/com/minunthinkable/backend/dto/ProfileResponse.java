package com.minunthinkable.backend.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.entity.PatientProfile;

public class ProfileResponse {

    private UUID id;
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;

    private String phone;
    private LocalDate dateOfBirth;

    private String specialization;
    private String licenseNumber;
    private Integer consultationDurationMinutes;

    private String profileType;

    public static ProfileResponse fromPatient(PatientProfile profile) {
        ProfileResponse response = new ProfileResponse();

        response.id = profile.getId();
        response.userId = profile.getUser().getId();
        response.email = profile.getUser().getEmail();
        response.firstName = profile.getUser().getFirstName();
        response.lastName = profile.getUser().getLastName();

        response.phone = profile.getPhone();
        response.dateOfBirth = profile.getDateOfBirth();

        response.profileType = "PATIENT";

        return response;
    }

    public static ProfileResponse fromDoctor(DoctorProfile profile) {
        ProfileResponse response = new ProfileResponse();

        response.id = profile.getId();
        response.userId = profile.getUser().getId();
        response.email = profile.getUser().getEmail();
        response.firstName = profile.getUser().getFirstName();
        response.lastName = profile.getUser().getLastName();

        response.phone = profile.getPhone();
        response.specialization = profile.getSpecialization();
        response.licenseNumber = profile.getLicenseNumber();
        response.consultationDurationMinutes =
                profile.getConsultationDurationMinutes();

        response.profileType = "DOCTOR";

        return response;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public Integer getConsultationDurationMinutes() {
        return consultationDurationMinutes;
    }

    public String getProfileType() {
        return profileType;
    }
}