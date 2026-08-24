package com.minunthinkable.backend.controller;

import com.minunthinkable.backend.dto.CreateDoctorLeaveRequest;
import com.minunthinkable.backend.dto.DoctorLeaveResponse;
import com.minunthinkable.backend.entity.DoctorLeave;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.DoctorLeaveService;
import com.minunthinkable.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctors")
public class DoctorLeaveController {

    private final DoctorLeaveService doctorLeaveService;
    private final UserService userService;

    public DoctorLeaveController(
            DoctorLeaveService doctorLeaveService,
            UserService userService
    ) {
        this.doctorLeaveService = doctorLeaveService;
        this.userService = userService;
    }

    @PostMapping("/{doctorId}/leave")
    public ResponseEntity<DoctorLeaveResponse> createLeave(
            @PathVariable UUID doctorId,
            @Valid @RequestBody CreateDoctorLeaveRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        if (!user.getId().equals(
                userService.getUserByDoctorProfileId(doctorId).getId()
        )) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        DoctorLeave leave =
                doctorLeaveService.createLeave(
                        doctorId,
                        request.getStartDate(),
                        request.getEndDate(),
                        request.getReason()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new DoctorLeaveResponse(leave));
    }

    @GetMapping("/{doctorId}/leave")
    public ResponseEntity<List<DoctorLeaveResponse>> getLeaves(
            @PathVariable UUID doctorId
    ) {
        return ResponseEntity.ok(
                doctorLeaveService
                        .getDoctorLeaves(doctorId)
                        .stream()
                        .map(DoctorLeaveResponse::new)
                        .toList()
        );
    }

    @DeleteMapping("/{doctorId}/leave/{leaveId}")
    public ResponseEntity<Void> deleteLeave(
            @PathVariable UUID doctorId,
            @PathVariable UUID leaveId,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        if (!user.getId().equals(
                userService.getUserByDoctorProfileId(doctorId).getId()
        )) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        doctorLeaveService.deleteLeave(
                doctorId,
                leaveId
        );

        return ResponseEntity.noContent().build();
    }
}