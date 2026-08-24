package com.minunthinkable.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.AiPrevisitBrief;

public interface AiPrevisitBriefRepository
        extends JpaRepository<AiPrevisitBrief, UUID> {

    Optional<AiPrevisitBrief>
    findByAppointmentId(UUID appointmentId);
}