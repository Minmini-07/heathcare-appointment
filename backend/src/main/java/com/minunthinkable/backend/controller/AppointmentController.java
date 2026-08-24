package com.minunthinkable.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.AppointmentResponse;
import com.minunthinkable.backend.dto.CreateAppointmentRequest;
import com.minunthinkable.backend.dto.RescheduleAppointmentRequest;
import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.AppointmentService;
import com.minunthinkable.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserService userService;

    public AppointmentController(
            AppointmentService appointmentService,
            UserService userService
    ) {
        this.appointmentService = appointmentService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        UUID patientId =
                userService.getPatientProfileId(
                        user.getId()
                );

        Appointment appointment =
                appointmentService.createAppointment(
                        patientId,
                        request.getDoctorId(),
                        request.getStartTime(),
                        request.getChiefComplaint(),
                        request.getPatientNotes()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new AppointmentResponse(
                                appointment
                        )
                );
    }

    @GetMapping("/patient")
    public ResponseEntity<List<AppointmentResponse>> getPatientAppointments(
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        UUID patientId =
                userService.getPatientProfileId(
                        user.getId()
                );

        List<AppointmentResponse> appointments =
                appointmentService
                        .getPatientAppointments(
                                patientId
                        )
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(
                appointments
        );
    }

    @PatchMapping("/{appointmentId}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable UUID appointmentId,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        UUID patientId =
                userService.getPatientProfileId(
                        user.getId()
                );

        Appointment appointment =
                appointmentService.cancelAppointment(
                        appointmentId,
                        patientId
                );

        return ResponseEntity.ok(
                new AppointmentResponse(
                        appointment
                )
        );
    }

    @PatchMapping("/{appointmentId}/reschedule")
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody RescheduleAppointmentRequest request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        UUID patientId =
                userService.getPatientProfileId(
                        user.getId()
                );

        Appointment appointment =
                appointmentService.rescheduleAppointment(
                        appointmentId,
                        patientId,
                        request.getStartTime()
                );

        return ResponseEntity.ok(
                new AppointmentResponse(
                        appointment
                )
        );
    }

    @PatchMapping("/{appointmentId}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(
            @PathVariable UUID appointmentId,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        Appointment appointment =
                appointmentService.completeAppointment(
                        appointmentId,
                        user.getId()
                );

        return ResponseEntity.ok(
                new AppointmentResponse(
                        appointment
                )
        );
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            @PathVariable UUID doctorId
    ) {

        List<AppointmentResponse> appointments =
                appointmentService
                        .getDoctorAppointments(
                                doctorId
                        )
                        .stream()
                        .map(AppointmentResponse::new)
                        .toList();

        return ResponseEntity.ok(
                appointments
        );
    }
}
