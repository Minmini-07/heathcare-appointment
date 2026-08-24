# CareSync Database Documentation

## 1. Overview

CareSync uses a relational database to persist users, healthcare profiles, appointments, availability, prescriptions, notifications, and Google Calendar credentials.

Database schema changes are version-controlled using Flyway migrations.

---

## 2. Main Database Entities

The major entities in the application include:

- User
- Doctor Profile
- Patient Profile
- Appointment
- Doctor Availability
- Doctor Leave
- Prescription
- AI Pre-Visit Brief
- Google Calendar Credential
- Notification

---

## 3. Entity Relationships

The high-level relationship between the main entities is:

```text
                         ┌─────────────────┐
                         │      User       │
                         └────────┬────────┘
                                  │
                    ┌─────────────┼─────────────┐
                    │             │             │
                    ▼             ▼             ▼
             ┌────────────┐ ┌────────────┐ ┌──────────────────┐
             │  Patient   │ │   Doctor   │ │ Google Calendar  │
             │  Profile   │ │  Profile   │ │   Credential     │
             └─────┬──────┘ └──────┬─────┘ └──────────────────┘
                   │               │
                   │               │
                   └───────┬───────┘
                           ▼
                    ┌──────────────┐
                    │ Appointment  │
                    └──────┬───────┘
                           │
             ┌─────────────┼─────────────┐
             │             │             │
             ▼             ▼             ▼
      ┌─────────────┐ ┌────────────┐ ┌─────────────────┐
      │ Prescription│ │ AI Previsit│ │  Notifications  │
      └─────────────┘ └────────────┘ └─────────────────┘

Doctor
  │
  ├── Availability
  │
  └── Leave
````

---

## 4. User

The `User` entity represents an authenticated CareSync account.

Users can have one of the following roles:

```text
PATIENT
DOCTOR
ADMIN
```

The user entity is also the central identity used by other application entities.

---

## 5. Doctor Profile

A doctor profile contains information associated with a healthcare provider.

A doctor is associated with a `User` account.

Doctor-related functionality includes:

* Doctor discovery
* Availability
* Leave management
* Appointments
* Prescription creation

---

## 6. Patient Profile

A patient profile contains healthcare-user information associated with a `User` account.

Patients can:

* Book appointments
* Manage appointments
* View prescriptions
* Create medication reminders
* Connect Google Calendar
* Access AI-assisted features

---

## 7. Appointment

The appointment entity represents a scheduled consultation between a patient and a doctor.

An appointment is associated with:

* Patient
* Doctor
* Start time
* End time
* Appointment status
* Chief complaint
* Patient notes

Appointments are the central entity connecting the patient and doctor workflows.

---

## 8. Doctor Availability

Doctor availability represents the time periods during which a doctor can accept appointments.

Availability information is used to generate valid appointment slots.

The appointment booking process checks availability before creating an appointment.

---

## 9. Doctor Leave

Doctor leave represents periods during which a doctor is unavailable.

Leave periods are considered when determining whether an appointment can be scheduled.

This prevents appointment booking during configured leave periods.

---

## 10. Prescription

Prescriptions are associated with appointments and allow doctors to provide medication-related information to patients.

The prescription functionality supports:

* Prescription creation
* Prescription text
* Association with an appointment
* Association with a doctor and patient
* Updated prescription information

---

## 11. AI Pre-Visit Brief

The AI pre-visit entity stores information generated for an appointment before a consultation.

The information is associated with the relevant appointment and can be accessed by authorized users.

The feature is intended to assist the healthcare workflow rather than replace professional medical judgment.

---

## 12. Google Calendar Credentials

Google Calendar credentials are stored separately from the main user information.

The `google_calendar_credentials` table contains information such as:

* Credential ID
* User ID
* Access token
* Refresh token
* Token expiry
* Created timestamp
* Updated timestamp

The user relationship is unique, meaning a user has at most one stored Google Calendar credential record.

The relationship is defined using:

```text
user_id → users.id
```

with cascading deletion when the associated user is removed.

---

## 13. Notifications

Notifications are associated with application users and are used to communicate relevant system events.

Examples include appointment-related notifications and other healthcare workflow updates.

---

## 14. Database Migrations

Flyway is used to version database schema changes.

Relevant migrations include:

```text
V3__create_prescriptions.sql
V4__add_prescription_text.sql
V5__add_prescription_updated_at.sql
V6__create_google_calendar_credentials.sql
```

Each migration is executed in sequence by Flyway.

This provides:

* Version-controlled schema changes
* Repeatable database setup
* Consistent development environments
* Safer database evolution

---

## 15. Google Calendar Table

The Google Calendar credential table is defined conceptually as:

```text
google_calendar_credentials
--------------------------------
id               UUID PRIMARY KEY
user_id          UUID UNIQUE NOT NULL
access_token     TEXT NOT NULL
refresh_token    TEXT
token_expiry     TIMESTAMP
created_at       TIMESTAMP NOT NULL
updated_at       TIMESTAMP NOT NULL
```

Foreign key:

```text
user_id → users(id)
```

Delete behavior:

```text
ON DELETE CASCADE
```

---

## 16. Data Integrity

The database uses relational constraints to maintain data integrity.

Examples include:

* Primary keys
* Foreign keys
* Unique constraints
* Non-null constraints
* Timestamp fields
* Entity relationships

The application also performs business-level validation before modifying appointment-related data.

---

## 17. Database Security

Database credentials are supplied through environment configuration rather than committed directly to the repository.

The repository contains an `.env.example` file containing placeholders for required configuration values.

Actual database passwords and API credentials must remain outside source control.

Then we do the final `git diff` / status cleanup → commit → push.
