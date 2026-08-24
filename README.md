# CareSync

CareSync is a full-stack healthcare appointment management platform designed to simplify the interaction between patients, doctors, and administrators.

The platform provides appointment scheduling, doctor availability management, prescriptions, AI-assisted pre/post-visit functionality, notifications, medication reminders, and Google Calendar integration.

---

## 1. Problem Statement

Managing healthcare appointments often involves fragmented processes for patients, doctors, and administrators.

Patients need a convenient way to discover doctors, view availability, book appointments, manage appointments, and access prescriptions.

Doctors need tools to manage their availability, appointments, patient information, prescriptions, and leave schedules.

Administrators need centralized visibility and management of users and healthcare profiles.

CareSync brings these workflows together into a single platform.

---

## 2. Objectives

The primary objectives of CareSync are:

- Simplify healthcare appointment booking.
- Provide separate workflows for patients, doctors, and administrators.
- Allow doctors to manage availability and leave.
- Allow patients to reschedule and cancel appointments.
- Provide prescription management.
- Provide AI-assisted pre-visit and post-visit functionality.
- Integrate appointments with Google Calendar.
- Provide notifications and medication reminders.
- Provide secure authentication and role-based authorization.

---

## 3. Key Features

### Patient

- Secure login.
- View available doctors.
- View doctor availability.
- Book appointments.
- View appointments.
- Reschedule appointments.
- Cancel appointments.
- View prescriptions.
- Connect Google Calendar.
- Automatically add appointments to Google Calendar.
- Receive notifications.
- Create medication reminders.
- Access AI-assisted healthcare summaries.

### Doctor

- Secure login.
- View appointments.
- Manage availability.
- Set consultation duration.
- Manage leave.
- View patient appointment information.
- Create prescriptions.
- Access AI-assisted pre/post-visit functionality.

### Administrator

- Secure login.
- View users.
- View doctors.
- View patients.
- Manage user activation/deactivation.
- View healthcare system information.

---

## 4. User Roles

CareSync supports three primary roles:

| Role | Responsibilities |
|------|------------------|
| Patient | Book and manage appointments, view doctors, prescriptions and reminders |
| Doctor | Manage availability, appointments, leave and prescriptions |
| Admin | Manage and monitor users, doctors and patients |

Role-based authorization is enforced at the backend.

---

## 5. Application Workflow

### Patient Appointment Workflow

1. Patient logs into CareSync.
2. Patient views available doctors.
3. Patient selects a doctor.
4. Patient views available appointment slots.
5. Patient selects a slot.
6. Patient provides appointment information.
7. Appointment is created.
8. The appointment is stored in the backend database.
9. If Google Calendar is connected, the appointment is added to the patient's calendar.
10. Notifications can be generated for the appointment.

### Doctor Workflow

1. Doctor logs into CareSync.
2. Doctor configures availability.
3. Doctor can specify consultation duration.
4. Patients can view available slots.
5. Doctor views booked appointments.
6. Doctor can manage patient-related consultation information.
7. Doctor can create prescriptions.

### Administration Workflow

1. Administrator logs into CareSync.
2. Administrator can view users.
3. Administrator can view doctors.
4. Administrator can view patients.
5. Administrator can manage user activation/deactivation.

---

## 6. Technology Stack

### Frontend

- React
- JavaScript
- CSS
- Vite

### Backend

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Maven

### Database

- PostgreSQL
- Flyway database migrations

### Authentication

- JWT-based authentication
- BCrypt password hashing
- Role-based authorization

### Integrations

- Google Calendar API
- Google Gemini / AI services
- Email services

---

## 7. System Architecture

CareSync follows a client-server architecture.

```text
                    ┌─────────────────────┐
                    │      CareSync       │
                    │     React UI        │
                    └──────────┬──────────┘
                               │
                               │ REST API
                               ▼
                    ┌─────────────────────┐
                    │    Spring Boot     │
                    │      Backend       │
                    └──────────┬──────────┘
                               │
              ┌────────────────┼────────────────┐
              │                │                │
              ▼                ▼                ▼
        ┌───────────┐   ┌──────────────┐  ┌──────────────┐
        │ PostgreSQL│   │ Google       │  │ AI Services  │
        │ Database  │   │ Calendar API │  │              │
        └───────────┘   └──────────────┘  └──────────────┘
```

## 8. Backend Architecture

The backend follows a layered architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

### Controllers

Controllers expose REST endpoints for frontend communication.

Examples include:

* Authentication
* Appointments
* Doctors
* Prescriptions
* Notifications
* Medication reminders
* AI pre-visit functionality
* Google Calendar

### Services

Services contain the application's business logic.

### Repositories

Repositories provide database access through Spring Data JPA.

### Entities

Entities represent persistent database objects.

---

## 9. Authentication and Security

CareSync uses JWT-based authentication.

The authentication flow is:

```text
User Login
    ↓
Backend validates credentials
    ↓
JWT generated
    ↓
Frontend stores authentication token
    ↓
Token sent with API requests
    ↓
JWT Authentication Filter
    ↓
User authenticated
    ↓
Role-based authorization
```

The backend uses Spring Security to protect API endpoints.

Passwords are stored using BCrypt hashing.

Different endpoints require different roles:

* Patient-only operations require `PATIENT`.
* Doctor-only operations require `DOCTOR`.
* Administrative operations require `ADMIN`.

---

## 10. Appointment Management

CareSync supports the complete appointment lifecycle.

Supported operations include:

* Appointment creation
* Appointment retrieval
* Appointment rescheduling
* Appointment cancellation
* Doctor availability
* Doctor leave management
* Appointment-related notifications

Appointments are associated with patients and doctors and contain scheduling information such as start and end times.

---

## 11. Doctor Availability

Doctors can configure their availability through the platform.

The system supports:

* Availability start time
* Availability end time
* Consultation duration
* Availability retrieval
* Availability deactivation
* Doctor leave management

Available appointment slots are generated based on the configured availability and consultation duration.

---

## 12. Prescription Management

Doctors can create prescriptions for patients.

Patients can access prescriptions associated with their appointments.

Prescription information is persisted in the backend database.

---

## 13. AI-Assisted Healthcare Features

CareSync includes AI-assisted functionality to support the healthcare workflow.

### AI Pre-Visit Summary

The system can generate a structured pre-visit summary using relevant appointment and patient information.

The purpose is to help organize information before a consultation.

### AI Post-Visit Functionality

CareSync also provides post-visit AI functionality intended to assist with processing information after a consultation.

AI functionality is implemented as a backend service and exposed through REST APIs.

---

## 14. Google Calendar Integration

CareSync integrates with Google Calendar using OAuth 2.0.

### Connection Flow

```text
CareSync
   ↓
Google Calendar Authorization
   ↓
User grants calendar permission
   ↓
OAuth callback
   ↓
Access / Refresh tokens stored
   ↓
Calendar connected
```

When a patient books an appointment after connecting Google Calendar, CareSync can create the corresponding appointment event in the patient's Google Calendar.

The stored credentials are associated with the CareSync user.

---

## 15. Notifications

CareSync provides notification functionality for healthcare-related events.

Notifications can be retrieved through the backend notification API.

This allows the frontend to present relevant updates to users.

---

## 16. Medication Reminders

Patients can create medication reminders through CareSync.

A reminder contains information such as:

* Medication
* Dosage
* Reminder time
* Reminder details

The reminder functionality is exposed through the backend API and integrated into the patient interface.

---

## 17. Database

The application uses PostgreSQL for persistent storage.

Database schema changes are managed using Flyway migrations.

Major database components include:

* Users
* Doctor profiles
* Patient profiles
* Appointments
* Prescriptions
* Google Calendar credentials
* AI pre-visit information
* Notifications
* Medication reminders

Database migrations are stored under:

```text
backend/src/main/resources/db/migration/
```

---

## 18. Project Structure

```text
CareSync
│
├── backend
│   ├── src
│   │   └── main
│   │       ├── java
│   │       │   └── com.minunthinkable.backend
│   │       │       ├── config
│   │       │       ├── controller
│   │       │       ├── dto
│   │       │       ├── entity
│   │       │       ├── repository
│   │       │       └── service
│   │       │
│   │       └── resources
│   │           ├── db
│   │           │   └── migration
│   │           └── application.properties
│   │
│   └── pom.xml
│
├── frontend
│   ├── src
│   │   ├── components
│   │   ├── pages
│   │   ├── services
│   │   ├── assets
│   │   ├── App.jsx
│   │   └── App.css
│   │
│   └── package.json
│
├── .env.example
└── README.md
```

---

## 19. Environment Variables

Create the required environment configuration using the provided `.env.example`.

Example:

```env
# Database
DB_URL=
DB_USERNAME=
DB_PASSWORD=

# Google Calendar
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
GOOGLE_REDIRECT_URI=http://localhost:8085/api/calendar/oauth/callback

# AI
GEMINI_API_KEY=
```

### Important

Actual credentials and secrets must never be committed to the repository.

Only placeholder values should be present in `.env.example`.

---

## 20. Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Build the project:

```bash
./mvnw clean install
```

On Windows:

```powershell
.\mvnw.cmd clean install
```

Run the backend:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8085
```

---

## 21. Frontend Setup

Navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend runs using the Vite development server.

---

## 22. Build Frontend for Production

```bash
cd frontend
npm run build
```

The production build is generated in:

```text
frontend/dist
```

---

## 23. API Communication

The frontend communicates with the Spring Boot backend using REST APIs.

Authentication tokens are included in protected requests.

The frontend API service is located at:

```text
frontend/src/services/api.js
```

Backend REST controllers are located at:

```text
backend/src/main/java/com/minunthinkable/backend/controller/
```

---

## 24. Security Considerations

CareSync implements several security mechanisms:

* JWT authentication
* BCrypt password hashing
* Role-based authorization
* Protected REST endpoints
* Environment-based secret configuration
* OAuth-based Google Calendar authorization
* No production credentials committed to source control

---

## 25. Future Enhancements

Potential future improvements include:

* Production cloud deployment
* Push notifications
* Advanced doctor search and filtering
* Appointment reminders through multiple channels
* Expanded AI-assisted clinical workflows
* Enhanced analytics dashboards
* Automated testing coverage
* Improved accessibility
* Mobile application support

---

## 26. Conclusion

CareSync provides a centralized platform for managing healthcare appointments and related workflows.

By combining appointment management, doctor availability, prescriptions, notifications, medication reminders, AI-assisted functionality, and Google Calendar integration, the platform aims to provide a more convenient and connected healthcare experience for patients, doctors, and administrators.

---

## 27. Project Status

The core application workflow has been implemented and integrated across the frontend and backend.

Major implemented components include:

* Authentication
* Role-based access control
* Patient workflows
* Doctor workflows
* Admin workflows
* Appointment management
* Doctor availability
* Doctor leave
* Prescription management
* AI-assisted features
* Notifications
* Medication reminders
* Google Calendar integration
