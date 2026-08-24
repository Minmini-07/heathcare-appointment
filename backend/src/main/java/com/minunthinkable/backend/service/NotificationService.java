package com.minunthinkable.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.Notification;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.NotificationRepository;
import com.minunthinkable.backend.repository.UserRepository;

@Service
@Transactional
public class NotificationService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SENDING = "SENDING";
    private static final String STATUS_SENT = "SENT";
    private static final String STATUS_FAILED = "FAILED";

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public Notification createNotification(
            UUID userId,
            Appointment appointment,
            String type,
            String recipient,
            String subject,
            String payload
    ) {
        User user
                = userRepository.findById(userId)
                        .orElseThrow(()
                                -> new ResourceNotFoundException(
                                "User not found: " + userId
                        )
                        );

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setAppointment(appointment);
        notification.setType(type);
        notification.setRecipient(recipient);
        notification.setSubject(subject);
        notification.setPayload(payload);
        notification.setStatus(STATUS_PENDING);
        notification.setRetryCount(0);
        notification.setMaxRetries(3);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Notification getNotification(UUID notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(()
                        -> new ResourceNotFoundException(
                        "Notification not found: " + notificationId
                )
                );
    }

    @Transactional(readOnly = true)
    public List<Notification> getPendingNotifications() {
        return notificationRepository
                .findByStatusOrderByCreatedAtAsc(STATUS_PENDING);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(
            UUID userId
    ) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "User not found: " + userId
            );
        }

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAppointmentNotifications(
            UUID appointmentId
    ) {
        return notificationRepository
                .findByAppointmentIdOrderByCreatedAtDesc(
                        appointmentId
                );
    }

    public Notification markSending(
            UUID notificationId
    ) {
        Notification notification = getNotification(
                notificationId
        );

        notification.setStatus(STATUS_SENDING);
        notification.setLastAttemptAt(
                LocalDateTime.now()
        );

        return notificationRepository.save(notification);
    }

    public Notification markSent(
            UUID notificationId
    ) {
        Notification notification = getNotification(
                notificationId
        );

        notification.setStatus(STATUS_SENT);
        notification.setSentAt(
                LocalDateTime.now()
        );
        notification.setErrorMessage(null);

        return notificationRepository.save(notification);
    }

    public Notification markFailed(
            UUID notificationId,
            String errorMessage
    ) {
        Notification notification = getNotification(
                notificationId
        );

        int retryCount = notification.getRetryCount() + 1;

        notification.setRetryCount(retryCount);
        notification.setErrorMessage(errorMessage);
        notification.setLastAttemptAt(
                LocalDateTime.now()
        );

        if (retryCount >= notification.getMaxRetries()) {
            notification.setStatus(STATUS_FAILED);
        } else {
            notification.setStatus(STATUS_PENDING);
        }

        return notificationRepository.save(notification);
    }
}