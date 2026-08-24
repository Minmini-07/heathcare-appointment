# CareSync API Documentation

## Base URL

```text
http://localhost:8085
````

Authentication-protected endpoints require:

```text
Authorization: Bearer <JWT>
```

---

## 1. Authentication

| Method | Endpoint          | Access | Purpose             |
| ------ | ----------------- | ------ | ------------------- |
| POST   | `/api/auth/login` | Public | Authenticate a user |
| POST   | `/api/users`      | Public | Register a user     |

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

Request:

```json
{
  "email": "user@example.com",
  "password": "password"
}
```

Returns an authentication token and user information.

---

# 2. Doctor APIs

## Get Doctors

```http
GET /api/doctors
```

Access:

```text
PATIENT
DOCTOR
ADMIN
```

Returns available doctors.

---

## Get Doctor Availability

```http
GET /api/doctors/{doctorId}/availability
```

Access:

```text
PATIENT
DOCTOR
ADMIN
```

Returns the doctor's available appointment slots.

---

## Create Availability

```http
POST /api/doctors/{doctorId}/availability
```

Access:

```text
DOCTOR
ADMIN
```

Creates a new availability period for a doctor.

---

## Delete Availability

```http
DELETE /api/doctors/availability/{availabilityId}
```

Access:

```text
DOCTOR
ADMIN
```

Deactivates an availability entry.

---

# 3. Doctor Leave APIs

## Get Doctor Leave

```http
GET /api/doctors/{doctorId}/leave
```

Access:

```text
PATIENT
DOCTOR
ADMIN
```

Returns leave periods for a doctor.

---

## Create Doctor Leave

```http
POST /api/doctors/{doctorId}/leave
```

Access:

```text
DOCTOR
ADMIN
```

Creates a leave period.

---

## Delete Doctor Leave

```http
DELETE /api/doctors/{doctorId}/leave/{leaveId}
```

Access:

```text
DOCTOR
ADMIN
```

Removes a leave period.

---

# 4. Appointment APIs

## Create Appointment

```http
POST /api/appointments
```

Access:

```text
PATIENT
```

Creates a new appointment.

The backend validates the requested appointment before saving it.

---

## Get Patient Appointments

```http
GET /api/appointments/patient
```

Access:

```text
PATIENT
```

Returns the authenticated patient's appointments.

---

## Get Doctor Appointments

```http
GET /api/appointments/doctor/{doctorId}/...
```

Access:

```text
DOCTOR
ADMIN
```

Returns appointments associated with a doctor.

---

## Reschedule Appointment

```http
PATCH /api/appointments/{appointmentId}/reschedule
```

Access:

```text
PATIENT
```

Changes the appointment time.

---

## Cancel Appointment

```http
PATCH /api/appointments/{appointmentId}/cancel
```

Access:

```text
PATIENT
```

Cancels an appointment.

---

# 5. Prescription APIs

## Create Prescription

```http
POST /api/appointments/{appointmentId}/prescription
```

Access:

```text
DOCTOR
```

Creates a prescription for an appointment.

---

## Get Prescription

```http
GET /api/appointments/{appointmentId}/prescription
```

Access:

```text
PATIENT
```

Returns the prescription associated with an appointment.

---

# 6. AI Pre-Visit APIs

## Create Pre-Visit Summary

```http
POST /api/appointments/{appointmentId}/previsit-summary
```

Access:

```text
PATIENT
DOCTOR
ADMIN
```

Generates an AI-assisted pre-visit summary for the appointment.

---

## Get Pre-Visit Summary

```http
GET /api/appointments/{appointmentId}/previsit-summary
```

Access:

```text
PATIENT
DOCTOR
ADMIN
```

Returns the generated pre-visit information.

---

# 7. Google Calendar APIs

## Generate Google Authorization URL

```http
GET /api/calendar/oauth/authorize
```

Access:

```text
Authenticated users
```

Generates the Google OAuth authorization URL.

The user is redirected to Google to grant Calendar permissions.

---

## Google OAuth Callback

```http
GET /api/calendar/oauth/callback
```

Parameters:

```text
code
state
```

The callback exchanges the authorization code for Google Calendar credentials.

The credentials are associated with the authenticated CareSync user.

---

# 8. Notification APIs

## Get Notifications

```http
GET /api/notifications
```

Access:

```text
Authenticated users
```

Returns notifications for the current user.

---

# 9. Medication Reminder APIs

## Create Medication Reminder

```http
POST /api/medication-reminders
```

Access:

```text
Authenticated users
```

Creates a medication reminder.

---

# 10. Administrative APIs

Administrative endpoints are protected using the `ADMIN` role.

## Get Users

```http
GET /api/admin/users
```

Returns registered users.

---

## Get Doctors

```http
GET /api/admin/doctors
```

Returns registered doctors.

---

## Get Patients

```http
GET /api/admin/patients
```

Returns registered patients.

---

## Activate User

```http
PATCH /api/admin/users/{userId}/activate
```

Activates a user account.

---

## Deactivate User

```http
PATCH /api/admin/users/{userId}/deactivate
```

Deactivates a user account.

---

# 11. Authorization Matrix

| Feature                   | Patient | Doctor | Admin |
| ------------------------- | :-----: | :----: | :---: |
| Login                     |    ✓    |    ✓   |   ✓   |
| Register                  |    ✓    |    ✓   |   ✓   |
| View Doctors              |    ✓    |    ✓   |   ✓   |
| View Availability         |    ✓    |    ✓   |   ✓   |
| Create Availability       |    —    |    ✓   |   ✓   |
| Manage Leave              |    —    |    ✓   |   ✓   |
| Book Appointment          |    ✓    |    —   |   —   |
| View Patient Appointments |    ✓    |    —   |   —   |
| View Doctor Appointments  |    —    |    ✓   |   ✓   |
| Reschedule Appointment    |    ✓    |    —   |   —   |
| Cancel Appointment        |    ✓    |    —   |   —   |
| Create Prescription       |    —    |    ✓   |   —   |
| View Prescription         |    ✓    |    —   |   —   |
| AI Pre-Visit              |    ✓    |    ✓   |   ✓   |
| Notifications             |    ✓    |    ✓   |   ✓   |
| Medication Reminders      |    ✓    |    —   |   —   |
| Google Calendar           |    ✓    |    ✓   |   ✓   |
| Admin Management          |    —    |    —   |   ✓   |

---

# 12. Common HTTP Responses

| Status Code | Meaning                            |
| ----------- | ---------------------------------- |
| 200         | Request successful                 |
| 201         | Resource successfully created      |
| 400         | Invalid request                    |
| 401         | Authentication required or invalid |
| 403         | User does not have permission      |
| 404         | Requested resource not found       |
| 500         | Internal server error              |

---

# 13. Authentication Example

A protected request should include the JWT:

```http
GET /api/appointments/patient
Authorization: Bearer <JWT>
```

The backend JWT filter:

1. Reads the Authorization header.
2. Extracts the Bearer token.
3. Validates the JWT.
4. Extracts the user ID.
5. Loads the user.
6. Verifies the account is active.
7. Sets the authenticated user and role.
8. Allows Spring Security to apply endpoint authorization.
