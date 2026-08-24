package com.minunthinkable.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.ProfileResponse;
import com.minunthinkable.backend.dto.UserResponse;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users =
                adminService.getAllUsers()
                        .stream()
                        .map(UserResponse::new)
                        .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable UUID id
    ) {
        User user = adminService.getUser(id);

        return ResponseEntity.ok(
                new UserResponse(user)
        );
    }

    @PatchMapping("/users/{id}/activate")
    public ResponseEntity<UserResponse> activateUser(
            @PathVariable UUID id
    ) {
        User user = adminService.activateUser(id);

        return ResponseEntity.ok(
                new UserResponse(user)
        );
    }

    @PatchMapping("/users/{id}/deactivate")
    public ResponseEntity<UserResponse> deactivateUser(
            @PathVariable UUID id
    ) {
        User user = adminService.deactivateUser(id);

        return ResponseEntity.ok(
                new UserResponse(user)
        );
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<ProfileResponse>> getAllDoctors() {

        List<ProfileResponse> doctors =
                adminService.getAllDoctors()
                        .stream()
                        .map(ProfileResponse::fromDoctor)
                        .toList();

        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/patients")
    public ResponseEntity<List<ProfileResponse>> getAllPatients() {

        List<ProfileResponse> patients =
                adminService.getAllPatients()
                        .stream()
                        .map(ProfileResponse::fromPatient)
                        .toList();

        return ResponseEntity.ok(patients);
    }
}