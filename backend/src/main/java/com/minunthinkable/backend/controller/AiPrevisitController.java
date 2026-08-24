package com.minunthinkable.backend.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.AiPrevisitBriefResponse;
import com.minunthinkable.backend.service.AiPrevisitService;

@RestController
@RequestMapping("/api/appointments")
public class AiPrevisitController {

    private final AiPrevisitService
            aiPrevisitService;

    public AiPrevisitController(
            AiPrevisitService aiPrevisitService
    ) {
        this.aiPrevisitService =
                aiPrevisitService;
    }

    @PostMapping(
            "/{appointmentId}/previsit-summary"
    )
    public ResponseEntity<AiPrevisitBriefResponse>
    generatePrevisitSummary(
            @PathVariable UUID appointmentId
    ) {

        return ResponseEntity.ok(
                new AiPrevisitBriefResponse(
                        aiPrevisitService.generate(
                                appointmentId
                        )
                )
        );
    }

    @GetMapping(
            "/{appointmentId}/previsit-summary"
    )
    public ResponseEntity<AiPrevisitBriefResponse>
    getPrevisitSummary(
            @PathVariable UUID appointmentId
    ) {

        return ResponseEntity.ok(
                new AiPrevisitBriefResponse(
                        aiPrevisitService.getBrief(
                                appointmentId
                        )
                )
        );
    }
}