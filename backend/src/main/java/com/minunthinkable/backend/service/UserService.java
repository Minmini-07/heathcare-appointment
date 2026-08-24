package com.minunthinkable.backend.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.User;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.DoctorProfileRepository;
import com.minunthinkable.backend.repository.PatientProfileRepository;
import com.minunthinkable.backend.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PatientProfileRepository patientProfileRepository,
            DoctorProfileRepository doctorProfileRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.patientProfileRepository = patientProfileRepository;
        this.doctorProfileRepository = doctorProfileRepository;
    }

    public User createUser(
            String email,
            String password,
            String firstName,
            String lastName,
            User.Role role
    ) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setActive(true);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(()
                        -> new ResourceNotFoundException(
                        "User not found: " + userId
                )
                );
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(()
                        -> new ResourceNotFoundException(
                        "User not found"
                )
                );
    }

    public void deactivateUser(UUID userId) {
        User user = getUserById(userId);
        user.setActive(false);
        userRepository.save(user);
    }

    public User getUserByDoctorProfileId(UUID doctorProfileId) {
        return doctorProfileRepository.findById(doctorProfileId)
                .orElseThrow(()
                        -> new ResourceNotFoundException(
                        "Doctor profile not found: " + doctorProfileId
                )
                )
                .getUser();
    }

    public UUID getPatientProfileId(UUID userId) {
        return patientProfileRepository.findByUserId(userId)
                .orElseThrow(()
                        -> new ResourceNotFoundException(
                        "Patient profile not found for user: " + userId
                )
                )
                .getId();
    }
}
