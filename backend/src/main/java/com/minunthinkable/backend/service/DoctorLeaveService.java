package com.minunthinkable.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.DoctorLeave;
import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.AppointmentRepository;
import com.minunthinkable.backend.repository.DoctorLeaveRepository;
import com.minunthinkable.backend.repository.DoctorProfileRepository;

@Service
@Transactional
public class DoctorLeaveService {

    private static final String STATUS_CONFIRMED = "CONFIRMED";

    private final DoctorLeaveRepository doctorLeaveRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    public DoctorLeaveService(
            DoctorLeaveRepository doctorLeaveRepository,
            DoctorProfileRepository doctorProfileRepository,
            AppointmentRepository appointmentRepository,
            NotificationService notificationService
    ) {
        this.doctorLeaveRepository =
                doctorLeaveRepository;

        this.doctorProfileRepository =
                doctorProfileRepository;

        this.appointmentRepository =
                appointmentRepository;

        this.notificationService =
                notificationService;
    }

    public DoctorLeave createLeave(
            UUID doctorId,
            LocalDate startDate,
            LocalDate endDate,
            String reason
    ) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must be before or equal to end date"
            );
        }

        DoctorProfile doctor =
                doctorProfileRepository.findById(doctorId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Doctor profile not found: "
                                                + doctorId
                                )
                        );

        boolean overlapping =
                doctorLeaveRepository
                        .existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                doctorId,
                                endDate,
                                startDate
                        );

        if (overlapping) {
            throw new DuplicateResourceException(
                    "Doctor already has leave during the requested period"
            );
        }

        DoctorLeave leave =
                new DoctorLeave();

        leave.setDoctor(doctor);
        leave.setStartDate(startDate);
        leave.setEndDate(endDate);
        leave.setReason(reason);

        DoctorLeave savedLeave =
                doctorLeaveRepository.save(leave);

        /*
         * Find all confirmed appointments that
         * fall inside the leave period.
         *
         * End date is made exclusive by adding
         * one day so that appointments on the
         * leave's end date are also included.
         */
        LocalDateTime leaveStart =
                startDate.atStartOfDay();

        LocalDateTime leaveEnd =
                endDate
                        .plusDays(1)
                        .atStartOfDay();

        List<Appointment> affectedAppointments =
                appointmentRepository
                        .findByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThanAndStatus(
                                doctorId,
                                leaveStart,
                                leaveEnd,
                                STATUS_CONFIRMED
                        );

        /*
         * Notify every affected patient.
         */
        for (Appointment appointment :
                affectedAppointments) {

            String patientEmail =
                    appointment
                            .getPatient()
                            .getUser()
                            .getEmail();

            String subject =
                    "Appointment affected by doctor leave";

            String payload =
                    "Your appointment on "
                            + appointment.getStartTime()
                            + " has been affected because your doctor "
                            + "is unavailable from "
                            + startDate
                            + " to "
                            + endDate
                            + ". Please reschedule your appointment.";

            notificationService.createNotification(
                    appointment
                            .getPatient()
                            .getUser()
                            .getId(),

                    appointment,

                    "DOCTOR_LEAVE",

                    patientEmail,

                    subject,

                    payload
            );
        }

        return savedLeave;
    }

    @Transactional(readOnly = true)
    public List<DoctorLeave> getDoctorLeaves(
            UUID doctorId
    ) {

        if (!doctorProfileRepository.existsById(
                doctorId
        )) {

            throw new ResourceNotFoundException(
                    "Doctor profile not found: "
                            + doctorId
            );
        }

        return doctorLeaveRepository
                .findByDoctorIdOrderByStartDateAsc(
                        doctorId
                );
    }

    public void deleteLeave(
            UUID doctorId,
            UUID leaveId
    ) {

        DoctorLeave leave =
                doctorLeaveRepository
                        .findById(leaveId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Doctor leave not found: "
                                                + leaveId
                                )
                        );

        if (!leave
                .getDoctor()
                .getId()
                .equals(doctorId)) {

            throw new ResourceNotFoundException(
                    "Doctor leave not found"
            );
        }

        doctorLeaveRepository.delete(leave);
    }

    @Transactional(readOnly = true)
    public boolean isDoctorOnLeave(
            UUID doctorId,
            LocalDate date
    ) {

        return doctorLeaveRepository
                .findByDoctorIdOrderByStartDateAsc(
                        doctorId
                )
                .stream()
                .anyMatch(leave ->
                        !date.isBefore(
                                leave.getStartDate()
                        )
                        &&
                        !date.isAfter(
                                leave.getEndDate()
                        )
                );
    }
}
