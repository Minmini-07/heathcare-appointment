# CareSync — Project Documentation

## 1. Project Overview

CareSync is a full-stack healthcare appointment management platform designed to simplify the interaction between patients, doctors, and administrators.

The platform provides a centralized system for:

- Patient registration and authentication
- Doctor discovery
- Doctor availability management
- Appointment booking
- Appointment rescheduling and cancellation
- Doctor leave management
- Prescription management
- AI-powered pre-visit summaries
- AI-powered post-visit assistance
- Medication reminders
- Notifications
- Google Calendar integration
- Administrative user and healthcare-provider management

The system follows a role-based architecture where patients, doctors, and administrators have different permissions and capabilities.

---

## 2. User Roles

CareSync supports three primary user roles.

### Patient

Patients can:

- Register and log in
- Browse available doctors
- View doctor availability
- Book appointments
- View their appointments
- Reschedule appointments
- Cancel appointments
- Connect their Google Calendar
- Automatically add appointments to Google Calendar
- View prescriptions
- Use medication reminders
- Access AI-assisted healthcare features
- Receive notifications

### Doctor

Doctors can:

- Log in
- View their appointments
- Manage availability
- Add doctor leave
- View patient-related appointment information
- Create prescriptions
- Use AI-assisted pre-visit and post-visit features

### Administrator

Administrators can:

- View registered users
- View patients
- View doctors
- Manage the healthcare platform
- Access administrative dashboards and management functions

---

## 3. System Architecture

CareSync follows a three-layer application architecture.

```text
                    ┌─────────────────────┐
                    │      Frontend       │
                    │     React + Vite    │
                    └──────────┬──────────┘
                               │
                               │ REST API
                               ▼
                    ┌─────────────────────┐
                    │       Backend       │
                    │ Spring Boot + Java  │
                    └──────────┬──────────┘
                               │
                ┌──────────────┼──────────────┐
                │              │              │
                ▼              ▼              ▼
          ┌──────────┐   ┌───────────┐   ┌─────────────┐
          │ Database │   │ Gemini AI  │   │ Google      │
          │          │   │ Services   │   │ Calendar    │
          └──────────┘   └───────────┘   └─────────────┘
````

### Frontend

The frontend is responsible for:

* User interface
* Authentication screens
* Patient dashboard
* Doctor dashboard
* Admin dashboard
* Appointment management
* Availability management
* Prescription interface
* Notifications
* Medication reminders
* AI feature interfaces

### Backend

The Spring Boot backend handles:

* Authentication
* Authorization
* Business logic
* Appointment management
* Doctor availability
* Doctor leave
* Prescription management
* AI services
* Notifications
* Google Calendar integration
* Database interaction

### Database

The backend uses a relational database accessed through Spring Data JPA.

Database schema changes are managed through Flyway migrations.

---

## 4. Technology Stack

### Frontend

* React
* Vite
* JavaScript
* CSS
* Fetch API

### Backend

* Java
* Spring Boot
* Spring Security
* Spring Data JPA
* Maven
* JWT Authentication

### Database

* PostgreSQL
* JPA / Hibernate
* Flyway

### External Services

* Google Calendar API
* Google OAuth 2.0
* Gemini API

---

## 5. Authentication and Authorization

CareSync uses JWT-based authentication.

### Login Flow

```text
User
  │
  ▼
Login Page
  │
  ▼
POST /api/auth/login
  │
  ▼
Spring Boot Authentication
  │
  ▼
JWT Token
  │
  ▼
Frontend stores token
  │
  ▼
Token sent with protected API requests
```

The JWT contains information such as:

* User ID
* Email
* Role
* Issued-at timestamp
* Expiration timestamp

Protected requests use:

```text
Authorization: Bearer <JWT>
```

### Role-Based Authorization

Spring Security restricts endpoints according to the authenticated user's role.

Supported roles:

```text
PATIENT
DOCTOR
ADMIN
```

This prevents users from accessing functionality that belongs to another role.

---

## 6. Appointment Management

The appointment system is the central functionality of CareSync.

### Appointment Booking Flow

```text
Patient
   │
   ▼
Select Doctor
   │
   ▼
View Availability
   │
   ▼
Select Time Slot
   │
   ▼
Enter Appointment Details
   │
   ▼
Book Appointment
   │
   ▼
Backend Validation
   │
   ├── Check doctor
   ├── Check availability
   ├── Check conflicts
   └── Create appointment
   │
   ▼
Appointment Stored
   │
   ├── Notification
   └── Google Calendar Event
```

The system validates appointment requests before storing them.

Patients can also:

* Reschedule appointments
* Cancel appointments
* View upcoming appointments
* View past appointments

---

## 7. Doctor Availability and Leave

Doctors can define their available consultation periods.

The system uses the configured consultation duration to generate appointment slots.

Doctors can also specify leave periods.

Leave information is considered when determining whether a doctor is available for an appointment.

This prevents patients from booking appointments during unavailable periods.

---

## 8. Prescription Management

Doctors can create prescriptions associated with patient appointments.

Prescription information can include:

* Medication details
* Prescription text
* Appointment association
* Patient association
* Doctor association
* Creation/update information

Patients can subsequently view prescriptions associated with their appointments.

---

## 9. AI-Assisted Healthcare Features

CareSync includes AI-assisted functionality to support the healthcare workflow.

### AI Pre-Visit Summary

The pre-visit feature helps summarize relevant information before a consultation.

The workflow is approximately:

```text
Patient / Appointment Data
          │
          ▼
AI Pre-Visit Service
          │
          ▼
AI Processing
          │
          ▼
Pre-Visit Brief
          │
          ▼
Doctor Dashboard
```

The generated information is intended to assist the doctor rather than replace medical decision-making.

### AI Post-Visit Feature

The post-visit functionality provides AI-assisted support after an appointment.

It is integrated into the post-visit workflow and works with appointment-related information.

---

## 10. Google Calendar Integration

CareSync supports Google Calendar integration using OAuth 2.0.

### Connection Flow

```text
CareSync
   │
   ▼
Google OAuth Authorization
   │
   ▼
User Grants Calendar Permission
   │
   ▼
OAuth Callback
   │
   ▼
Authorization Code
   │
   ▼
Access + Refresh Tokens
   │
   ▼
Stored in Database
```

Google Calendar credentials are associated with the CareSync user.

After connecting a calendar, a newly booked appointment can be added to the user's Google Calendar.

### Calendar Event

The generated event contains information such as:

* Appointment title
* Doctor name
* Chief complaint
* Patient notes
* Appointment start time
* Appointment end time

The calendar integration is designed so that a calendar failure does not invalidate an otherwise successful appointment booking.

---

## 11. Notifications

CareSync provides notification functionality for relevant healthcare events.

Notifications are exposed through backend APIs and displayed through the frontend.

The notification system can be used to inform users about appointment-related updates and other relevant events.

---

## 12. Medication Reminders

Patients can create medication reminders through the application.

A reminder contains information such as:

* Medication
* Dosage
* Reminder time
* Associated user

The frontend communicates with the backend reminder API to create and manage reminders.

---

## 13. Database Migrations

Database schema changes are managed using Flyway.

Current migrations include functionality for:

* Prescription storage
* Prescription text
* Prescription timestamps
* Google Calendar credentials

Example migration structure:

```text
backend/
└── src/
    └── main/
        └── resources/
            └── db/
                └── migration/
                    ├── V3__create_prescriptions.sql
                    ├── V4__add_prescription_text.sql
                    ├── V5__add_prescription_updated_at.sql
                    └── V6__create_google_calendar_credentials.sql
```

This allows database changes to be version-controlled alongside the application code.

---

## 14. API Communication

The React frontend communicates with the Spring Boot backend using REST APIs.

The frontend API layer centralizes backend requests.

Typical request flow:

```text
React Component
      │
      ▼
Frontend API Service
      │
      ▼
HTTP Request
      │
      ▼
Spring Boot Controller
      │
      ▼
Service Layer
      │
      ▼
Repository
      │
      ▼
Database
```

Authentication tokens are attached to protected requests.

---

## 15. Backend Structure

The backend follows a layered structure.

```text
backend/
└── src/
    └── main/
        ├── java/
        │   └── com/minunthinkable/backend/
        │       ├── config/
        │       ├── controller/
        │       ├── dto/
        │       ├── entity/
        │       ├── repository/
        │       └── service/
        │
        └── resources/
            ├── application.properties
            └── db/
                └── migration/
```

### Controllers

Controllers expose REST endpoints.

Examples include:

* Authentication
* Appointments
* Prescriptions
* Notifications
* Medication reminders
* AI services
* Google Calendar
* Administration

### Services

The service layer contains business logic.

### Repositories

Repositories provide database access through Spring Data JPA.

### Entities

Entities represent persistent database models.

### DTOs

DTOs are used for structured request and response data.

---

## 16. Frontend Structure

```text
frontend/
└── src/
    ├── components/
    ├── pages/
    ├── services/
    ├── assets/
    ├── App.jsx
    └── App.css
```

### Pages

Major pages include:

* Login
* Patient Dashboard
* Doctor Dashboard
* Admin Dashboard
* My Appointments
* Doctor Availability
* Post Visit
* Admin Users
* Admin Doctors
* Admin Patients

### Components

Reusable UI functionality is implemented as React components.

Examples include:

* Medication Reminder
* Notification-related components
* Appointment-related components

---

## 17. Security Considerations

The application includes several security mechanisms:

* JWT-based authentication
* Role-based authorization
* Password hashing
* Protected backend endpoints
* Environment-based configuration for secrets
* OAuth-based Google Calendar authorization
* Database-level foreign-key relationships

Sensitive credentials should be provided through environment variables and must not be committed to the repository.

---

## 18. Environment Configuration

A `.env.example` file is provided as a template.

Required configuration includes:

```text
DB_URL=
DB_USERNAME=
DB_PASSWORD=

GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
GOOGLE_REDIRECT_URI=http://localhost:8085/api/calendar/oauth/callback

GEMINI_API_KEY=
```

Actual credentials must be configured locally and should not be committed to Git.

---

## 19. Running the Backend

Navigate to the backend directory:

```powershell
cd backend
```

Run the application using Maven:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on the configured application port.

For compilation:

```powershell
.\mvnw.cmd clean compile
```

---

## 20. Running the Frontend

Navigate to the frontend directory:

```powershell
cd frontend
```

Install dependencies:

```powershell
npm install
```

Start the development server:

```powershell
npm run dev
```

The frontend can then be accessed through the URL displayed by Vite.

---

## 21. Development Workflow

The project follows a feature-based development workflow.

Typical development process:

```text
Feature Requirement
       │
       ▼
Frontend / Backend Implementation
       │
       ▼
Database Migration (if required)
       │
       ▼
Compile / Build
       │
       ▼
Manual Feature Verification
       │
       ▼
Git Commit
       │
       ▼
Git Push
```

---

## 22. Error Handling

The backend uses HTTP status codes to communicate API results.

Common statuses include:

| Status | Meaning                        |
| ------ | ------------------------------ |
| 200    | Request successful             |
| 201    | Resource created               |
| 400    | Invalid request                |
| 401    | Authentication required/failed |
| 403    | Access forbidden               |
| 404    | Resource not found             |
| 500    | Internal server error          |

The frontend uses API responses to display appropriate feedback to users.

---

## 23. Design Goals

The main design goals of CareSync are:

1. Simplify healthcare appointment management.
2. Provide separate workflows for patients, doctors, and administrators.
3. Reduce manual appointment coordination.
4. Integrate appointments with users' calendars.
5. Provide AI-assisted healthcare workflows.
6. Maintain secure role-based access.
7. Keep the system modular and maintainable.
8. Provide a centralized platform for healthcare-related interactions.

---

## 24. Project Status

The major implemented functionality includes:

* Authentication
* Role-based access
* Patient dashboard
* Doctor dashboard
* Admin dashboard
* Doctor discovery
* Doctor availability
* Doctor leave
* Appointment booking
* Appointment rescheduling
* Appointment cancellation
* Prescription management
* Notifications
* Medication reminders
* AI pre-visit functionality
* AI post-visit functionality
* Google Calendar OAuth integration
* Automatic Google Calendar appointment events

The application has been manually verified for the core appointment and Google Calendar workflow.

---

## 25. Important Note

CareSync is a software project intended to demonstrate healthcare appointment management and supporting digital workflows.

AI-generated information is intended as assistance within the application and should not be treated as a replacement for professional medical judgment.
