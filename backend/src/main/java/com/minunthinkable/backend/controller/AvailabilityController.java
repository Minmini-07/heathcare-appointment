package com.minunthinkable.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.AvailabilityResponse;
import com.minunthinkable.backend.dto.CreateAvailabilityRequest;
import com.minunthinkable.backend.dto.ProfileResponse;
import com.minunthinkable.backend.entity.DoctorAvailability;
import com.minunthinkable.backend.service.AvailabilityService;
import com.minunthinkable.backend.service.DoctorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/doctors")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final DoctorService doctorService;

    public AvailabilityController(
            AvailabilityService availabilityService,
            DoctorService doctorService
    ) {
        this.availabilityService = availabilityService;
        this.doctorService = doctorService;
    }

    // =========================
    // Doctor discovery
    // =========================

    @GetMapping
    public ResponseEntity<List<ProfileResponse>> getAllDoctors() {

        List<ProfileResponse> doctors =
                doctorService.getAllDoctors()
                        .stream()
                        .map(ProfileResponse::fromDoctor)
                        .toList();

        return ResponseEntity.ok(doctors);
    }

    // =========================
    // Availability
    // =========================

    @PostMapping("/{doctorId}/availability")
    public ResponseEntity<AvailabilityResponse> createAvailability(
            @PathVariable UUID doctorId,
            @Valid @RequestBody CreateAvailabilityRequest request
    ) {
        DoctorAvailability availability =
                availabilityService.createAvailability(
                        doctorId,
                        request.getDayOfWeek(),
                        request.getStartTime(),
                        request.getEndTime()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new AvailabilityResponse(availability));
    }

    @GetMapping("/{doctorId}/availability")
    public ResponseEntity<List<AvailabilityResponse>> getAvailability(
            @PathVariable UUID doctorId
    ) {
        List<AvailabilityResponse> response =
                availabilityService
                        .getDoctorAvailability(doctorId)
                        .stream()
                        .map(AvailabilityResponse::new)
                        .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/availability/{availabilityId}")
    public ResponseEntity<Void> deactivateAvailability(
            @PathVariable UUID availabilityId
    ) {
        availabilityService.deactivateAvailability(
                availabilityId
        );

        return ResponseEntity.noContent().build();
    }
}