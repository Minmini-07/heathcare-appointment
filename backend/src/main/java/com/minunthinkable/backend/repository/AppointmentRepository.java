package com.minunthinkable.backend.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.minunthinkable.backend.entity.Appointment;

public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    boolean existsByDoctorIdAndStartTimeAndStatus(
            UUID doctorId,
            LocalDateTime startTime,
            String status
    );

    List<Appointment> findByDoctorIdOrderByStartTimeAsc(
            UUID doctorId
    );

    List<Appointment> findByPatientIdOrderByStartTimeAsc(
            UUID patientId
    );

    Optional<Appointment> findByIdAndPatientId(
            UUID appointmentId,
            UUID patientId
    );

    List<Appointment> findByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatus(
            UUID doctorId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status
    );
}
