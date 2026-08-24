package com.minunthinkable.backend.service;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minunthinkable.backend.entity.DoctorAvailability;
import com.minunthinkable.backend.entity.DoctorProfile;
import com.minunthinkable.backend.exception.DuplicateResourceException;
import com.minunthinkable.backend.exception.ResourceNotFoundException;
import com.minunthinkable.backend.repository.DoctorAvailabilityRepository;
import com.minunthinkable.backend.repository.DoctorProfileRepository;

@Service
@Transactional
public class AvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorProfileRepository doctorProfileRepository;

    public AvailabilityService(
            DoctorAvailabilityRepository availabilityRepository,
            DoctorProfileRepository doctorProfileRepository
    ) {
        this.availabilityRepository = availabilityRepository;
        this.doctorProfileRepository = doctorProfileRepository;
    }

    public DoctorAvailability createAvailability(
            UUID doctorId,
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime endTime
    ) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required"
            );
        }

        if (startTime.equals(endTime)
                || startTime.isAfter(endTime)) {
            throw new IllegalArgumentException(
                    "Start time must be before end time"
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

        List<DoctorAvailability> existing =
                availabilityRepository
                        .findByDoctorIdOrderByDayOfWeekAscStartTimeAsc(
                                doctorId
                        );

        for (DoctorAvailability availability : existing) {

            boolean sameAvailability =
                    availability.getDayOfWeek().equals(dayOfWeek)
                            && availability.getStartTime()
                            .equals(startTime)
                            && availability.getEndTime()
                            .equals(endTime);

            if (sameAvailability) {

                /*
                 * The database has a unique constraint on:
                 *
                 * doctor_id + day_of_week + start_time + end_time
                 *
                 * Therefore, if the same slot already exists but
                 * was previously deactivated, reactivate that
                 * existing record instead of inserting a new one.
                 */
                if (!availability.isActive()) {
                    availability.setActive(true);

                    return availabilityRepository.save(
                            availability
                    );
                }

                throw new DuplicateResourceException(
                        "This availability already exists"
                );
            }
        }

        DoctorAvailability availability =
                new DoctorAvailability();

        availability.setDoctor(doctor);
        availability.setDayOfWeek(dayOfWeek);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setActive(true);

        return availabilityRepository.save(availability);
    }

    @Transactional(readOnly = true)
    public List<DoctorAvailability> getDoctorAvailability(
            UUID doctorId
    ) {
        if (!doctorProfileRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException(
                    "Doctor profile not found: " + doctorId
            );
        }

        return availabilityRepository
                .findByDoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                        doctorId
                );
    }

    public void deactivateAvailability(
            UUID availabilityId
    ) {
        DoctorAvailability availability =
                availabilityRepository.findById(availabilityId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Availability not found: "
                                                + availabilityId
                                )
                        );

        availability.setActive(false);

        availabilityRepository.save(availability);
    }
}