package com.minunthinkable.backend.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.CreatePrescriptionRequest;
import com.minunthinkable.backend.dto.PrescriptionResponse;
import com.minunthinkable.backend.entity.Prescription;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.PrescriptionService;
import com.minunthinkable.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final UserService userService;

    public PrescriptionController(
            PrescriptionService prescriptionService,
            UserService userService
    ) {
        this.prescriptionService =
                prescriptionService;

        this.userService =
                userService;
    }

    @PostMapping("/{appointmentId}/prescription")
    public ResponseEntity<PrescriptionResponse> savePrescription(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody CreatePrescriptionRequest request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        Prescription prescription =
                prescriptionService.savePrescription(
                        appointmentId,
                        user.getId(),
                        request.getPrescriptionText(),
                        request.getClinicalNotes()
                );

        return ResponseEntity.ok(
                new PrescriptionResponse(
                        prescription
                )
        );
    }

    /*
     * Doctor loads an existing prescription
     * after refreshing the Post-Visit page.
     */
    @GetMapping("/{appointmentId}/prescription/doctor")
    public ResponseEntity<PrescriptionResponse> getPrescriptionForDoctor(
            @PathVariable UUID appointmentId,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        Prescription prescription =
                prescriptionService
                        .getPrescriptionForDoctor(
                                appointmentId,
                                user.getId()
                        );

        return ResponseEntity.ok(
                new PrescriptionResponse(
                        prescription
                )
        );
    }

    /*
     * Patient loads prescription.
     */
    @GetMapping("/{appointmentId}/prescription")
    public ResponseEntity<PrescriptionResponse> getPrescription(
            @PathVariable UUID appointmentId,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        UUID patientId =
                userService.getPatientProfileId(
                        user.getId()
                );

        Prescription prescription =
                prescriptionService
                        .getPrescriptionForPatient(
                                appointmentId,
                                patientId
                        );

        return ResponseEntity.ok(
                new PrescriptionResponse(
                        prescription
                )
        );
    }
}