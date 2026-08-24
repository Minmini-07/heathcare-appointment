package com.minunthinkable.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.repository.DoctorProfileRepository;

@Service
@Transactional
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;

    public DoctorService(
            DoctorProfileRepository doctorProfileRepository
    ) {
        this.doctorProfileRepository = doctorProfileRepository;
    }

    @Transactional(readOnly = true)
    public List<DoctorProfile> getAllDoctors() {
        return doctorProfileRepository.findAll();
    }
}