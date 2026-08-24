package com.minunthinkable.backend.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.entity.PatientProfile;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.IllegalProfileRoleException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.DoctorProfileRepository;
import com.minunthinkable.backend.repository.PatientProfileRepository;

@Service
@Transactional
public class ProfileService {

    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserService userService;

    public ProfileService(
            PatientProfileRepository patientProfileRepository,
            DoctorProfileRepository doctorProfileRepository,
            UserService userService
    ) {
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.userService = userService;
    }

    public PatientProfile createPatientProfile(
            UUID userId,
            LocalDate dateOfBirth,
            String phone
    ) {
        User user = userService.getUserById(userId);

        if (user.getRole() != User.Role.PATIENT) {
            throw new IllegalProfileRoleException(
                    "User must have PATIENT role"
            );
        }

        if (patientProfileRepository.findByUserId(userId).isPresent()) {
            throw new DuplicateResourceException(
                    "Patient profile already exists"
            );
        }

        PatientProfile profile = new PatientProfile();
        profile.setUser(user);
        profile.setDateOfBirth(dateOfBirth);
        profile.setPhone(phone);

        return patientProfileRepository.save(profile);
    }

    public DoctorProfile createDoctorProfile(
            UUID userId,
            String specialization,
            String licenseNumber,
            String phone,
            Integer consultationDurationMinutes
    ) {
        User user = userService.getUserById(userId);

        if (user.getRole() != User.Role.DOCTOR) {
            throw new IllegalProfileRoleException(
                    "User must have DOCTOR role"
            );
        }

        if (doctorProfileRepository.findByUserId(userId).isPresent()) {
            throw new DuplicateResourceException(
                    "Doctor profile already exists"
            );
        }

        DoctorProfile profile = new DoctorProfile();
        profile.setUser(user);
        profile.setSpecialization(specialization);
        profile.setLicenseNumber(licenseNumber);
        profile.setPhone(phone);

        if (consultationDurationMinutes != null) {
            profile.setConsultationDurationMinutes(
                    consultationDurationMinutes
            );
        }

        return doctorProfileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public DoctorProfile getDoctorProfile(UUID userId) {
        return doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor profile not found for user: " + userId
                        )
                );
    }
}