package com.minunthinkable.backend.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.Notification;

@Service
public class NotificationProcessor {

    private final NotificationService notificationService;
    private final EmailService emailService;

    public NotificationProcessor(
            NotificationService notificationService,
            EmailService emailService
    ) {
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void processPendingNotifications() {

        List<Notification> notifications =
                notificationService.getPendingNotifications();

        for (Notification notification : notifications) {
            processNotification(notification);
        }
    }

    private void processNotification(
            Notification notification
    ) {

        try {
            notificationService.markSending(
                    notification.getId()
            );

            emailService.send(notification);

            notificationService.markSent(
                    notification.getId()
            );

        } catch (Exception exception) {

            notificationService.markFailed(
                    notification.getId(),
                    exception.getMessage()
            );
        }
    }
}