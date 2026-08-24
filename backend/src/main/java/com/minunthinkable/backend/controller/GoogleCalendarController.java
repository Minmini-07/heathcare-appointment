package com.minunthinkable.backend.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.GoogleCalendarService;

@RestController
@RequestMapping("/api/calendar/oauth")
public class GoogleCalendarController {

    private final GoogleCalendarService googleCalendarService;

    public GoogleCalendarController(
            GoogleCalendarService googleCalendarService
    ) {
        this.googleCalendarService =
                googleCalendarService;
    }

    @GetMapping("/authorize")
    public ResponseEntity<String> authorize(
            Authentication authentication
    ) throws Exception {

        User user =
                (User) authentication.getPrincipal();

        String url =
                googleCalendarService
                        .getAuthorizationUrl(
                                user.getId()
                        );

        return ResponseEntity.ok(url);
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(
            @RequestParam String code,
            @RequestParam String state
    ) throws Exception {

        UUID userId =
                UUID.fromString(state);

        googleCalendarService.handleCallback(
                code,
                userId
        );

        return ResponseEntity.ok(
                "Google Calendar connected successfully. You can close this page."
        );
    }
}
