package com.minunthinkable.backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.DoctorLeave;

public interface DoctorLeaveRepository
        extends JpaRepository<DoctorLeave, UUID> {

    List<DoctorLeave> findByDoctorIdOrderByStartDateAsc(
            UUID doctorId
    );

    boolean existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID doctorId,
            LocalDate endDate,
            LocalDate startDate
    );
}