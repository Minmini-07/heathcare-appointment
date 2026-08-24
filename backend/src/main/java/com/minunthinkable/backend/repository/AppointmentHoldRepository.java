package com.minunthinkable.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.AppointmentHold;

public interface AppointmentHoldRepository
        extends JpaRepository<AppointmentHold, UUID> {

    boolean existsByDoctorIdAndStartTimeAndStatus(
            UUID doctorId,
            LocalDateTime startTime,
            String status
    );

    List<AppointmentHold> findByStatusAndExpiresAtBefore(
            String status,
            LocalDateTime time
    );
}