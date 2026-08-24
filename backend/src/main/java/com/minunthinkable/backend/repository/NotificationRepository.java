package com.minunthinkable.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    List<Notification> findByStatusOrderByCreatedAtAsc(
            String status
    );

    List<Notification> findByUserIdOrderByCreatedAtDesc(
            UUID userId
    );

    List<Notification> findByAppointmentIdOrderByCreatedAtDesc(
            UUID appointmentId
    );
}