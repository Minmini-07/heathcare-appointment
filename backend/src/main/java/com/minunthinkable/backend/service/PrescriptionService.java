package com.minunthinkable.backend.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.Appointment;
import com.minunthinkable.backend.entity.Prescription;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.AppointmentRepository;
import com.minunthinkable.backend.repository.PrescriptionRepository;

@Service
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.prescriptionRepository =
                prescriptionRepository;

        this.appointmentRepository =
                appointmentRepository;
    }

    public Prescription savePrescription(
            UUID appointmentId,
            UUID userId,
            String prescriptionText,
            String clinicalNotes
    ) {

        Appointment appointment =
                appointmentRepository
                        .findById(appointmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Appointment not found"
                                )
                        );

        /*
         * Make sure the logged-in doctor owns
         * this appointment.
         */
        if (!appointment
                .getDoctor()
                .getUser()
                .getId()
                .equals(userId)) {

            throw new ResourceNotFoundException(
                    "Appointment not found"
            );
        }

        /*
         * Save clinical notes on the appointment.
         */
        appointment.setDoctorNotes(
                clinicalNotes == null
                        ? null
                        : clinicalNotes.trim()
        );

        appointmentRepository.save(
                appointment
        );

        /*
         * Find existing prescription or create
         * a new one.
         */
        Prescription prescription =
                prescriptionRepository
                        .findByAppointmentId(
                                appointmentId
                        )
                        .orElseGet(
                                Prescription::new
                        );

        /*
         * IMPORTANT:
         *
         * The database requires doctor_id and
         * patient_id to be NOT NULL.
         *
         * Both are obtained directly from the
         * appointment.
         */
        prescription.setAppointment(
                appointment
        );

        prescription.setDoctor(
                appointment.getDoctor()
        );

        prescription.setPatient(
                appointment.getPatient()
        );

        prescription.setPrescriptionText(
                prescriptionText.trim()
        );

        LocalDateTime now =
                LocalDateTime.now();

        if (prescription.getCreatedAt() == null) {
            prescription.setCreatedAt(now);
        }

        prescription.setUpdatedAt(now);

        return prescriptionRepository.save(
                prescription
        );
    }

    @Transactional(readOnly = true)
    public Prescription getPrescriptionForPatient(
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

        return prescriptionRepository
                .findByAppointmentId(
                        appointment.getId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prescription not found"
                        )
                );
    }

    @Transactional(readOnly = true)
    public Prescription getPrescriptionForDoctor(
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

        return prescriptionRepository
                .findByAppointmentId(
                        appointmentId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prescription not found"
                        )
                );
    }
}