package com.minunthinkable.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.AppointmentHold;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.AppointmentHoldRepository;

@Service
@Transactional
public class AppointmentHoldService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_EXPIRED = "EXPIRED";

    private final AppointmentHoldRepository appointmentHoldRepository;

    public AppointmentHoldService(
            AppointmentHoldRepository appointmentHoldRepository
    ) {
        this.appointmentHoldRepository = appointmentHoldRepository;
    }

    public AppointmentHold createHold(
            AppointmentHold hold
    ) {
        expireOldHolds();

        boolean slotHeld
                = appointmentHoldRepository
                        .existsByDoctorIdAndStartTimeAndStatus(
                                hold.getDoctor().getId(),
                                hold.getStartTime(),
                                STATUS_ACTIVE
                        );

        if (slotHeld) {
            throw new DuplicateResourceException(
                    "The selected appointment slot is temporarily held"
            );
        }

        return appointmentHoldRepository.save(hold);
    }

    public void expireOldHolds() {
        LocalDateTime now = LocalDateTime.now();

        List<AppointmentHold> expiredHolds
                = appointmentHoldRepository
                        .findByStatusAndExpiresAtBefore(
                                STATUS_ACTIVE,
                                now
                        );

        for (AppointmentHold hold : expiredHolds) {
            hold.setStatus(STATUS_EXPIRED);
        }

        if (!expiredHolds.isEmpty()) {
            appointmentHoldRepository.saveAll(expiredHolds);
        }
    }

    public AppointmentHold getHold(UUID holdId) {
        expireOldHolds();

        AppointmentHold hold
                = appointmentHoldRepository.findById(holdId)
                        .orElseThrow(()
                                -> new ResourceNotFoundException(
                                "Appointment hold not found: " + holdId
                        )
                        );

        return hold;
    }
}