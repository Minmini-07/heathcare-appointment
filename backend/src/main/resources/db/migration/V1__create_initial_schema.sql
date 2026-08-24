CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- =========================================================
-- USERS
-- =========================================================

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_users_role
        CHECK (role IN ('PATIENT', 'DOCTOR', 'ADMIN'))
);

-- =========================================================
-- PATIENT PROFILE
-- =========================================================

CREATE TABLE patient_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    date_of_birth DATE,
    phone VARCHAR(30),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_patient_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- =========================================================
-- DOCTOR PROFILE
-- =========================================================

CREATE TABLE doctor_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    specialization VARCHAR(150) NOT NULL,
    license_number VARCHAR(100) UNIQUE,
    phone VARCHAR(30),
    consultation_duration_minutes INTEGER NOT NULL DEFAULT 30,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_doctor_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_consultation_duration
        CHECK (consultation_duration_minutes > 0)
);

-- =========================================================
-- DOCTOR AVAILABILITY
-- =========================================================

CREATE TABLE doctor_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL,
    day_of_week INTEGER NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_availability_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor_profiles(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_day_of_week
        CHECK (day_of_week BETWEEN 1 AND 7),

    CONSTRAINT chk_availability_time
        CHECK (start_time < end_time),

    CONSTRAINT uq_doctor_availability
        UNIQUE (doctor_id, day_of_week, start_time, end_time)
);

-- =========================================================
-- DOCTOR LEAVE
-- =========================================================

CREATE TABLE doctor_leave (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id UUID NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_leave_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor_profiles(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_leave_dates
        CHECK (start_date <= end_date)
);

-- =========================================================
-- APPOINTMENTS
-- =========================================================

CREATE TABLE appointments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(30) NOT NULL,
    chief_complaint TEXT,
    patient_notes TEXT,
    doctor_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id)
        REFERENCES patient_profiles(id),

    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor_profiles(id),

    CONSTRAINT chk_appointment_time
        CHECK (start_time < end_time),

    CONSTRAINT chk_appointment_status
        CHECK (
            status IN (
                'HELD',
                'CONFIRMED',
                'COMPLETED',
                'CANCELLED',
                'NO_SHOW'
            )
        ),

    CONSTRAINT uq_doctor_appointment_slot
        UNIQUE (doctor_id, start_time)
);

CREATE INDEX idx_appointments_patient
    ON appointments(patient_id);

CREATE INDEX idx_appointments_doctor
    ON appointments(doctor_id);

CREATE INDEX idx_appointments_start_time
    ON appointments(start_time);

-- =========================================================
-- APPOINTMENT HOLDS
-- =========================================================

CREATE TABLE appointment_holds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_hold_patient
        FOREIGN KEY (patient_id)
        REFERENCES patient_profiles(id),

    CONSTRAINT fk_hold_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor_profiles(id),

    CONSTRAINT chk_hold_time
        CHECK (start_time < end_time),

    CONSTRAINT chk_hold_status
        CHECK (
            status IN ('ACTIVE', 'EXPIRED', 'CONVERTED', 'CANCELLED')
        )
);

CREATE INDEX idx_appointment_holds_expiry
    ON appointment_holds(expires_at);

CREATE INDEX idx_appointment_holds_slot
    ON appointment_holds(doctor_id, start_time);

-- =========================================================
-- AI PRE-VISIT BRIEFS
-- =========================================================

CREATE TABLE ai_previsit_briefs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL UNIQUE,
    urgency VARCHAR(20),
    chief_complaint TEXT,
    suggested_questions JSONB,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    generation_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    error_message TEXT,

    CONSTRAINT fk_previsit_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_previsit_urgency
        CHECK (
            urgency IS NULL
            OR urgency IN ('LOW', 'MEDIUM', 'HIGH')
        ),

    CONSTRAINT chk_previsit_status
        CHECK (
            generation_status IN ('SUCCESS', 'FAILED')
        )
);

-- =========================================================
-- AI POST-VISIT SUMMARIES
-- =========================================================

CREATE TABLE ai_postvisit_summaries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL UNIQUE,
    summary TEXT,
    follow_up_steps JSONB,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    generation_status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    error_message TEXT,

    CONSTRAINT fk_postvisit_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_postvisit_status
        CHECK (
            generation_status IN ('SUCCESS', 'FAILED')
        )
);

-- =========================================================
-- PRESCRIPTIONS
-- =========================================================

CREATE TABLE prescriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL UNIQUE,
    doctor_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    instructions TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_prescription_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_prescription_doctor
        FOREIGN KEY (doctor_id)
        REFERENCES doctor_profiles(id),

    CONSTRAINT fk_prescription_patient
        FOREIGN KEY (patient_id)
        REFERENCES patient_profiles(id)
);

-- =========================================================
-- PRESCRIPTION ITEMS
-- =========================================================

CREATE TABLE prescription_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    prescription_id UUID NOT NULL,
    medicine_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration VARCHAR(100),
    instructions TEXT,

    CONSTRAINT fk_prescription_item
        FOREIGN KEY (prescription_id)
        REFERENCES prescriptions(id)
        ON DELETE CASCADE
);

-- =========================================================
-- MEDICATION REMINDERS
-- =========================================================

CREATE TABLE medication_reminders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    prescription_item_id UUID NOT NULL,
    reminder_time TIME NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_medication_reminder
        FOREIGN KEY (prescription_item_id)
        REFERENCES prescription_items(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_reminder_dates
        CHECK (end_date IS NULL OR start_date <= end_date)
);

-- =========================================================
-- GOOGLE CALENDAR EVENTS
-- =========================================================

CREATE TABLE calendar_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL UNIQUE,
    provider VARCHAR(30) NOT NULL DEFAULT 'GOOGLE',
    external_event_id VARCHAR(255) UNIQUE,
    sync_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    last_synced_at TIMESTAMP,
    error_message TEXT,

    CONSTRAINT fk_calendar_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_calendar_provider
        CHECK (provider IN ('GOOGLE')),

    CONSTRAINT chk_calendar_status
        CHECK (
            sync_status IN ('PENDING', 'SYNCED', 'FAILED')
        )
);

-- =========================================================
-- NOTIFICATIONS
-- =========================================================

CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    appointment_id UUID,
    type VARCHAR(50) NOT NULL,
    recipient VARCHAR(255) NOT NULL,
    subject VARCHAR(255),
    payload JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INTEGER NOT NULL DEFAULT 0,
    max_retries INTEGER NOT NULL DEFAULT 3,
    last_attempt_at TIMESTAMP,
    sent_at TIMESTAMP,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_notification_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_notification_status
        CHECK (
            status IN ('PENDING', 'SENDING', 'SENT', 'FAILED')
        ),

    CONSTRAINT chk_retry_count
        CHECK (retry_count >= 0),

    CONSTRAINT chk_max_retries
        CHECK (max_retries > 0)
);

CREATE INDEX idx_notifications_pending
    ON notifications(status, retry_count);

CREATE INDEX idx_notifications_user
    ON notifications(user_id);