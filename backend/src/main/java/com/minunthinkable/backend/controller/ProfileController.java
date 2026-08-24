package com.minunthinkable.backend.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.CreateDoctorProfileRequest;
import com.minunthinkable.backend.dto.CreatePatientProfileRequest;
import com.minunthinkable.backend.dto.ProfileResponse;
import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.entity.PatientProfile;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.ProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(
            ProfileService profileService
    ) {
        this.profileService = profileService;
    }

    @PostMapping("/{userId}/patient-profile")
    public ResponseEntity<ProfileResponse> createPatientProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody CreatePatientProfileRequest request
    ) {
        PatientProfile profile =
                profileService.createPatientProfile(
                        userId,
                        request.getDateOfBirth(),
                        request.getPhone()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProfileResponse.fromPatient(profile));
    }

    @PostMapping("/{userId}/doctor-profile")
    public ResponseEntity<ProfileResponse> createDoctorProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody CreateDoctorProfileRequest request
    ) {
        DoctorProfile profile =
                profileService.createDoctorProfile(
                        userId,
                        request.getSpecialization(),
                        request.getLicenseNumber(),
                        request.getPhone(),
                        request.getConsultationDurationMinutes()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProfileResponse.fromDoctor(profile));
    }

    @GetMapping("/me/doctor-profile")
    public ResponseEntity<ProfileResponse> getMyDoctorProfile(
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        DoctorProfile profile =
                profileService.getDoctorProfile(
                        user.getId()
                );

        return ResponseEntity.ok(
                ProfileResponse.fromDoctor(profile)
        );
    }
}