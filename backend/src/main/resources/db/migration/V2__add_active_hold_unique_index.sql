-- Prevent two ACTIVE holds from existing for the same doctor slot.
CREATE UNIQUE INDEX uq_active_doctor_hold_slot
    ON appointment_holds (doctor_id, start_time)
    WHERE status = 'ACTIVE';
