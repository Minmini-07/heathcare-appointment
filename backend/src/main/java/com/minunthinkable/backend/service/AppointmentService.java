package com.minunthinkable.backend.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.AppointmentHold;
import com.minunthinkable.backend.entity.DoctorAvailability;
import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.entity.PatientProfile;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.InvalidAppointmentStateException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.AppointmentRepository;
import com.minunthinkable.backend.repository.DoctorAvailabilityRepository;
import com.minunthinkable.backend.repository.DoctorProfileRepository;
import com.minunthinkable.backend.repository.PatientProfileRepository;

@Service
@Transactional
public class AppointmentService {

    private static final String STATUS_CONFIRMED =
            "CONFIRMED";

    private final AppointmentRepository appointmentRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorLeaveService doctorLeaveService;
    private final AppointmentHoldService appointmentHoldService;
    private final NotificationService notificationService;
    private final GoogleCalendarService googleCalendarService;
    private final GoogleCalendarService googleCalendarService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientProfileRepository patientProfileRepository,
            DoctorProfileRepository doctorProfileRepository,
            DoctorAvailabilityRepository availabilityRepository,
            DoctorLeaveService doctorLeaveService,
            AppointmentHoldService appointmentHoldService,
            NotificationService notificationService,
            GoogleCalendarService googleCalendarService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.availabilityRepository = availabilityRepository;
        this.doctorLeaveService = doctorLeaveService;
        this.appointmentHoldService = appointmentHoldService;
        this.notificationService = notificationService;
        this.googleCalendarService = googleCalendarService;
        this.googleCalendarService = googleCalendarService;
    }

    public Appointment createAppointment(
            UUID patientId,
            UUID doctorId,
            LocalDateTime startTime,
            String chiefComplaint,
            String patientNotes
    ) {

        PatientProfile patient =
                patientProfileRepository.findById(patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Patient profile not found: "
                                                + patientId
                                )
                        );

        DoctorProfile doctor =
                doctorProfileRepository.findById(doctorId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Doctor profile not found: "
                                                + doctorId
                                )
                        );

        LocalDateTime now =
                LocalDateTime.now();

        if (!startTime.isAfter(now)) {
            throw new IllegalArgumentException(
                    "Appointment must be scheduled in the future"
            );
        }

        int dayOfWeek =
                convertDayOfWeek(
                        startTime.getDayOfWeek()
                );

        LocalTime requestedStart =
                startTime.toLocalTime();

        int duration =
                doctor.getConsultationDurationMinutes();

        LocalDateTime endTime =
                startTime.plusMinutes(duration);

        LocalTime requestedEnd =
                endTime.toLocalTime();

        List<DoctorAvailability> availabilityList =
                availabilityRepository
                        .findByDoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                                doctorId
                        );

        boolean insideAvailability =
                availabilityList.stream().anyMatch(
                        availability ->
                                availability.getDayOfWeek()
                                        == dayOfWeek
                                &&
                                !requestedStart.isBefore(
                                        availability.getStartTime()
                                )
                                &&
                                !requestedEnd.isAfter(
                                        availability.getEndTime()
                                )
                );

        if (!insideAvailability) {
            throw new IllegalArgumentException(
                    "Doctor is not available for the requested time"
            );
        }

        if (doctorLeaveService.isDoctorOnLeave(
                doctorId,
                startTime.toLocalDate()
        )) {
            throw new IllegalArgumentException(
                    "Doctor is on leave for the requested date"
            );
        }

        if (appointmentRepository
                .existsByDoctorIdAndStartTimeAndStatus(
                        doctorId,
                        startTime,
                        STATUS_CONFIRMED
                )) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is already booked"
            );
        }

        AppointmentHold hold =
                new AppointmentHold();

        hold.setPatient(patient);
        hold.setDoctor(doctor);
        hold.setStartTime(startTime);
        hold.setEndTime(endTime);
        hold.setExpiresAt(
                LocalDateTime.now().plusMinutes(5)
        );
        hold.setStatus("ACTIVE");

        try {

            appointmentHoldService.createHold(
                    hold
            );

        } catch (
                DataIntegrityViolationException exception
        ) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is temporarily held"
            );
        }

        Appointment appointment =
                new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setStatus(
                STATUS_CONFIRMED
        );
        appointment.setChiefComplaint(
                chiefComplaint
        );
        appointment.setPatientNotes(
                patientNotes
        );

        try {

            Appointment savedAppointment =
                    appointmentRepository.save(
                            appointment
                    );

            hold.setStatus(
                    "CONVERTED"
            );

            notificationService.createNotification(
                    patient.getUser().getId(),
                    savedAppointment,
                    "APPOINTMENT_BOOKED",
                    patient.getUser().getEmail(),
                    "Appointment booked successfully",
                    null
            );

            googleCalendarService.createAppointmentEvent(
                    patient.getUser().getId(),
                    savedAppointment
            );

            return savedAppointment;

        } catch (
                DataIntegrityViolationException exception
        ) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is already booked"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<Appointment> getPatientAppointments(
            UUID patientId
    ) {

        if (!patientProfileRepository.existsById(
                patientId
        )) {

            throw new ResourceNotFoundException(
                    "Patient profile not found: "
                            + patientId
            );
        }

        return appointmentRepository
                .findByPatientIdOrderByStartTimeAsc(
                        patientId
                );
    }

    @Transactional(readOnly = true)
    public List<Appointment> getDoctorAppointments(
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

        return appointmentRepository
                .findByDoctorIdOrderByStartTimeAsc(
                        doctorId
                );
    }

    public Appointment cancelAppointment(
            UUID appointmentId,
            UUID patientId
    ) {

        Appointment appointment =
                appointmentRepository
                        .findByIdAndPatientId(
                                appointmentId,
                                patientId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found"
                                )
                        );

        if (!STATUS_CONFIRMED.equals(
                appointment.getStatus()
        )) {

            throw new InvalidAppointmentStateException(
                    "Only confirmed appointments can be cancelled"
            );
        }

        appointment.setStatus(
                "CANCELLED"
        );

        Appointment savedAppointment =
                appointmentRepository.save(
                        appointment
                );

        notificationService.createNotification(
                appointment
                        .getPatient()
                        .getUser()
                        .getId(),
                savedAppointment,
                "APPOINTMENT_CANCELLED",
                appointment
                        .getPatient()
                        .getUser()
                        .getEmail(),
                "Appointment cancelled",
                null
        );

        return savedAppointment;
    }

    public Appointment rescheduleAppointment(
            UUID appointmentId,
            UUID patientId,
            LocalDateTime newStartTime
    ) {

        Appointment appointment =
                appointmentRepository
                        .findByIdAndPatientId(
                                appointmentId,
                                patientId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found"
                                )
                        );

        if (!STATUS_CONFIRMED.equals(
                appointment.getStatus()
        )) {

            throw new InvalidAppointmentStateException(
                    "Only confirmed appointments can be rescheduled"
            );
        }

        LocalDateTime now =
                LocalDateTime.now();

        if (!newStartTime.isAfter(now)) {

            throw new IllegalArgumentException(
                    "Appointment must be scheduled in the future"
            );
        }

        DoctorProfile doctor =
                appointment.getDoctor();

        UUID doctorId =
                doctor.getId();

        int dayOfWeek =
                convertDayOfWeek(
                        newStartTime.getDayOfWeek()
                );

        LocalTime requestedStart =
                newStartTime.toLocalTime();

        int duration =
                doctor.getConsultationDurationMinutes();

        LocalDateTime newEndTime =
                newStartTime.plusMinutes(
                        duration
                );

        LocalTime requestedEnd =
                newEndTime.toLocalTime();

        List<DoctorAvailability> availabilityList =
                availabilityRepository
                        .findByDoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                                doctorId
                        );

        boolean insideAvailability =
                availabilityList.stream().anyMatch(
                        availability ->
                                availability.getDayOfWeek()
                                        == dayOfWeek
                                &&
                                !requestedStart.isBefore(
                                        availability.getStartTime()
                                )
                                &&
                                !requestedEnd.isAfter(
                                        availability.getEndTime()
                                )
                );

        if (!insideAvailability) {

            throw new IllegalArgumentException(
                    "Doctor is not available for the requested time"
            );
        }

        if (doctorLeaveService.isDoctorOnLeave(
                doctorId,
                newStartTime.toLocalDate()
        )) {

            throw new IllegalArgumentException(
                    "Doctor is on leave for the requested date"
            );
        }

        if (newStartTime.equals(
                appointment.getStartTime()
        )) {

            return appointment;
        }

        if (appointmentRepository
                .existsByDoctorIdAndStartTimeAndStatus(
                        doctorId,
                        newStartTime,
                        STATUS_CONFIRMED
                )) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is already booked"
            );
        }

        AppointmentHold hold =
                new AppointmentHold();

        hold.setPatient(
                appointment.getPatient()
        );

        hold.setDoctor(
                doctor
        );

        hold.setStartTime(
                newStartTime
        );

        hold.setEndTime(
                newEndTime
        );

        hold.setExpiresAt(
                LocalDateTime.now().plusMinutes(5)
        );

        hold.setStatus(
                "ACTIVE"
        );

        try {

            appointmentHoldService.createHold(
                    hold
            );

        } catch (
                DataIntegrityViolationException exception
        ) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is temporarily held"
            );
        }

        appointment.setStartTime(
                newStartTime
        );

        appointment.setEndTime(
                newEndTime
        );

        try {

            Appointment savedAppointment =
                    appointmentRepository.save(
                            appointment
                    );

            hold.setStatus(
                    "CONVERTED"
            );

            notificationService.createNotification(
                    appointment
                            .getPatient()
                            .getUser()
                            .getId(),
                    savedAppointment,
                    "APPOINTMENT_RESCHEDULED",
                    appointment
                            .getPatient()
                            .getUser()
                            .getEmail(),
                    "Appointment rescheduled successfully",
                    null
            );

            return savedAppointment;

        } catch (
                DataIntegrityViolationException exception
        ) {

            throw new DuplicateResourceException(
                    "The selected appointment slot is already booked"
            );
        }
    }

    public Appointment completeAppointment(
            UUID appointmentId,
            UUID doctorUserId
    ) {

        Appointment appointment =
                appointmentRepository
                        .findById(appointmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found"
                                )
                        );

        if (!appointment
                .getDoctor()
                .getUser()
                .getId()
                .equals(doctorUserId)) {

            throw new ResourceNotFoundException(
                    "Appointment not found"
            );
        }

        if (!STATUS_CONFIRMED.equals(
                appointment.getStatus()
        )) {

            throw new InvalidAppointmentStateException(
                    "Only confirmed appointments can be completed"
            );
        }

        appointment.setStatus(
                "COMPLETED"
        );

        return appointmentRepository.save(
                appointment
        );
    }

    private int convertDayOfWeek(
            DayOfWeek dayOfWeek
    ) {

        return dayOfWeek.getValue();
    }
}


