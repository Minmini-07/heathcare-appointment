package com.minunthinkable.backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.minunthinkable.backend.entity.Notification;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(
            JavaMailSender mailSender
    ) {
        this.mailSender = mailSender;
    }

    public void send(Notification notification) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(notification.getRecipient());
        message.setSubject(notification.getSubject());
        message.setText(buildMessageBody(notification));

        mailSender.send(message);
    }

    private String buildMessageBody(
            Notification notification
    ) {

        String type = notification.getType();

        if ("APPOINTMENT_BOOKED".equals(type)) {
            return """
                    Your appointment has been booked successfully.

                    Please check your healthcare appointment details
                    for the scheduled date and time.

                    Thank you.
                    """;
        }

        if ("APPOINTMENT_CANCELLED".equals(type)) {
            return """
                    Your appointment has been cancelled successfully.

                    If you need another appointment, please book
                    a new available slot.

                    Thank you.
                    """;
        }

        return """
                You have a new notification from
                CareSync Healthcare.

                Thank you.
                """;
    }
}

