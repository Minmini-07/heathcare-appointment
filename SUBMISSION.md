# CareSync — Submission Document

## 1. Project Title

# CareSync

### Healthcare Appointment Management Platform

CareSync is a full-stack healthcare appointment management platform that connects patients, doctors, and administrators through a centralized digital system.

---

## 2. Project Objective

The objective of CareSync is to simplify healthcare appointment management by providing a single platform for:

- Patient and doctor management
- Doctor discovery
- Appointment scheduling
- Availability and leave management
- Prescription management
- Notifications
- Medication reminders
- AI-assisted healthcare workflows
- Google Calendar integration
- Administrative management

---

## 3. Key Features

### Authentication

- User registration
- Secure login
- JWT-based authentication
- Role-based authorization
- Support for Patient, Doctor, and Admin roles

### Patient Features

- Browse doctors
- View doctor availability
- Book appointments
- View appointments
- Reschedule appointments
- Cancel appointments
- View prescriptions
- Create medication reminders
- Receive notifications
- Connect Google Calendar
- Automatically add appointments to Google Calendar
- Access AI-assisted features

### Doctor Features

- View appointments
- Manage availability
- Manage leave periods
- View appointment information
- Create prescriptions
- Access AI-assisted pre-visit functionality

### Admin Features

- View users
- View doctors
- View patients
- Manage user accounts
- Access administrative dashboards

### AI Features

- AI-assisted pre-visit summaries
- AI-assisted post-visit functionality

### Google Calendar

- Google OAuth 2.0 integration
- Calendar permission management
- Secure credential storage
- Automatic appointment event creation

---

## 4. Technology Stack

### Frontend

- React
- Vite
- JavaScript
- CSS

### Backend

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Maven
- JWT

### Database

- PostgreSQL
- Hibernate / JPA
- Flyway

### Integrations

- Google Calendar API
- Google OAuth 2.0
- Gemini API

---

## 5. Architecture

The application follows a client-server architecture.

```text
                    ┌──────────────────────┐
                    │       CareSync       │
                    │      Frontend        │
                    │    React + Vite      │
                    └──────────┬───────────┘
                               │
                               │ REST APIs
                               ▼
                    ┌──────────────────────┐
                    │       Backend        │
                    │ Spring Boot + Java   │
                    └──────────┬───────────┘
                               │
                ┌──────────────┼──────────────┐
                │              │              │
                ▼              ▼              ▼
        ┌─────────────┐ ┌────────────┐ ┌──────────────┐
        │ PostgreSQL  │ │ Gemini API │ │Google        │
        │  Database   │ │            │ │Calendar API  │
        └─────────────┘ └────────────┘ └──────────────┘
````

---

## 6. Security

The application implements:

* JWT authentication
* Role-based authorization
* Password hashing
* Protected REST endpoints
* Active-user validation
* Environment-based secret configuration
* OAuth 2.0 for Google Calendar

Sensitive credentials are not intended to be stored in source control.

---

## 7. Appointment Workflow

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
Book Appointment
   │
   ▼
Backend Validation
   │
   ▼
Appointment Created
   │
   ├───────────────┐
   ▼               ▼
Notification   Google Calendar
                    │
                    ▼
              Calendar Event
```

The appointment workflow validates availability before creating an appointment.

---

## 8. Google Calendar Workflow

```text
CareSync
   │
   ▼
Google OAuth
   │
   ▼
User Grants Permission
   │
   ▼
OAuth Callback
   │
   ▼
Access / Refresh Tokens
   │
   ▼
Stored for User
   │
   ▼
Appointment Booking
   │
   ▼
Google Calendar Event
```

Google Calendar integration allows patients to automatically add their appointments to their connected calendar.

---

## 9. AI-Assisted Workflow

CareSync incorporates AI into the healthcare workflow.

### Pre-Visit

```text
Appointment Information
          │
          ▼
     AI Processing
          │
          ▼
   Pre-Visit Summary
          │
          ▼
     Doctor Workflow
```

The AI functionality is designed as an assistive feature and does not replace professional medical judgment.

---

## 10. Database Management

Database schema changes are managed using Flyway migrations.

Relevant migrations include:

```text
V3__create_prescriptions.sql
V4__add_prescription_text.sql
V5__add_prescription_updated_at.sql
V6__create_google_calendar_credentials.sql
```

The database uses relational constraints such as:

* Primary keys
* Foreign keys
* Unique constraints
* Non-null constraints

---

## 11. Project Structure

```text
CareSync/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/minunthinkable/backend/
│   │       │       ├── config/
│   │       │       ├── controller/
│   │       │       ├── dto/
│   │       │       ├── entity/
│   │       │       ├── repository/
│   │       │       └── service/
│   │       │
│   │       └── resources/
│   │           └── db/migration/
│   │
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── assets/
│   │   └── App.jsx
│   │
│   └── package.json
│
├── README.md
├── DOCUMENTATION.md
├── API_DOCUMENTATION.md
├── DATABASE.md
└── SUBMISSION.md
```

---

## 12. Running the Application

### Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

The frontend communicates with the Spring Boot backend through REST APIs.

---

## 13. Environment Configuration

The project provides an `.env.example` file containing placeholders for required configuration.

```text
DB_URL=
DB_USERNAME=
DB_PASSWORD=

GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
GOOGLE_REDIRECT_URI=http://localhost:8085/api/calendar/oauth/callback

GEMINI_API_KEY=
```

Actual credentials must be configured locally.

---

## 14. Documentation

Additional project documentation is provided in:

| Document               | Description                          |
| ---------------------- | ------------------------------------ |
| `README.md`            | Project overview and getting started |
| `DOCUMENTATION.md`     | Detailed technical documentation     |
| `API_DOCUMENTATION.md` | REST API documentation               |
| `DATABASE.md`          | Database and migration documentation |
| `SUBMISSION.md`        | Submission overview                  |

---

## 15. Implementation Highlights

The implemented system demonstrates integration between multiple application layers:

```text
React Frontend
      │
      ▼
REST API
      │
      ▼
Spring Boot
      │
      ├── Spring Security
      ├── Service Layer
      ├── JPA / Hibernate
      └── External Integrations
                │
                ├── Gemini
                └── Google Calendar
      │
      ▼
PostgreSQL
```

This architecture keeps the frontend, business logic, persistence, and external integrations separated into maintainable components.

---

## 16. Testing / Verification

The core application workflows were manually verified during development.

Verified functionality includes:

* User authentication
* Role-based access
* Doctor discovery
* Availability retrieval
* Appointment booking
* Appointment cancellation
* Appointment management
* Google OAuth authorization
* Google Calendar connection
* Automatic appointment event creation in Google Calendar

The Google Calendar integration was successfully verified by confirming that a booked appointment appeared in the connected Google Calendar.

---

## 17. Limitations

The following considerations apply to the current implementation:

* The application is intended as a project demonstration rather than a production healthcare platform.
* AI-generated information should be treated as assistive information.
* Production deployment would require production-grade secret management.
* Production deployment would require HTTPS and appropriately configured OAuth redirect URLs.
* Additional automated testing would be recommended for a production deployment.

---

## 18. Future Enhancements

Potential future improvements include:

* Automated unit and integration test coverage
* Production deployment
* Advanced notification scheduling
* More comprehensive calendar synchronization
* Enhanced AI personalization
* Additional healthcare workflow integrations
* Improved audit logging
* More granular permission management
* Production-grade monitoring and observability

---

## 19. Conclusion

CareSync provides a centralized healthcare appointment management experience for patients, doctors, and administrators.

The platform combines appointment management, role-based security, AI-assisted workflows, prescription management, notifications, medication reminders, and Google Calendar integration into a single full-stack application.

The project demonstrates the integration of modern frontend, backend, database, authentication, AI, and third-party API technologies in a complete healthcare-oriented software solution.
