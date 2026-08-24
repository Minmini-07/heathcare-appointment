package com.minunthinkable.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minunthinkable.backend.dto.NotificationResponse;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService
    ) {
        this.notificationService =
                notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        List<NotificationResponse> notifications =
                notificationService
                        .getUserNotifications(user.getId())
                        .stream()
                        .map(NotificationResponse::new)
                        .toList();

        return ResponseEntity.ok(notifications);
    }
}
