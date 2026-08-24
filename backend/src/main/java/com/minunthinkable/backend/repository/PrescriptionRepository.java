package com.minunthinkable.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.Prescription;

public interface PrescriptionRepository
        extends JpaRepository<Prescription, UUID> {

    Optional<Prescription> findByAppointmentId(
            UUID appointmentId
    );
}