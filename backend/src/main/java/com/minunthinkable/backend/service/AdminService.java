package com.minunthinkable.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.entity.PatientProfile;
import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.DoctorProfileRepository;
import com.minunthinkable.backend.repository.PatientProfileRepository;
import com.minunthinkable.backend.repository.UserRepository;

@Service
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;

    public AdminService(
            UserRepository userRepository,
            DoctorProfileRepository doctorProfileRepository,
            PatientProfileRepository patientProfileRepository
    ) {
        this.userRepository = userRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + userId
                        )
                );
    }

    public User activateUser(UUID userId) {
        User user = getUser(userId);

        user.setActive(true);

        return userRepository.save(user);
    }

    public User deactivateUser(UUID userId) {
        User user = getUser(userId);

        user.setActive(false);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<DoctorProfile> getAllDoctors() {
        return doctorProfileRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PatientProfile> getAllPatients() {
        return patientProfileRepository.findAll();
    }
}