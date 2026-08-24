package com.minunthinkable.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.DoctorAvailability;

public interface DoctorAvailabilityRepository
        extends JpaRepository<DoctorAvailability, UUID> {

    List<DoctorAvailability> findByDoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
            UUID doctorId
    );

    List<DoctorAvailability> findByDoctorIdOrderByDayOfWeekAscStartTimeAsc(
            UUID doctorId
    );
}