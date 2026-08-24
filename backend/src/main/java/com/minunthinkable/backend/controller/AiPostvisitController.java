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

import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.AiPostvisitService;

@RestController
@RequestMapping("/api/appointments")
public class AiPostvisitController {

    private final AiPostvisitService service;

    public AiPostvisitController(
            AiPostvisitService service
    ) {
        this.service = service;
    }

    @PostMapping(
            "/{appointmentId}/postvisit-summary"
    )
    public ResponseEntity<?> generate(
            @PathVariable UUID appointmentId,
            @RequestBody PostvisitRequest request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                service.generate(
                        appointmentId,
                        user.getId(),
                        request.notes(),
                        request.prescription()
                )
        );
    }

    @GetMapping(
            "/{appointmentId}/postvisit-summary"
    )
    public ResponseEntity<?> get(
            @PathVariable UUID appointmentId
    ) {

        return ResponseEntity.ok(
                service.get(
                        appointmentId
                )
        );
    }

    public record PostvisitRequest(
            String notes,
            String prescription
    ) {}
}
