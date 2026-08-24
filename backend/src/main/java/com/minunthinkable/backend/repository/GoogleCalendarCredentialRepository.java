package com.minunthinkable.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.GoogleCalendarCredential;

public interface GoogleCalendarCredentialRepository
        extends JpaRepository<GoogleCalendarCredential, UUID> {

    Optional<GoogleCalendarCredential> findByUserId(UUID userId);
}
