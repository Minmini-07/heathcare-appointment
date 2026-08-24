const API_BASE_URL = 'http://localhost:8085';

export async function login(email, password) {
  const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      email,
      password,
    }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Login failed');
  }

  return data;
}

export async function getDoctors() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(`${API_BASE_URL}/api/doctors`, {
    method: 'GET',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Failed to load doctors');
  }

  return data;
}

export async function getDoctorAvailability(doctorId) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/${doctorId}/availability`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load doctor availability'
    );
  }

  return data;
}

export async function createAppointment(
  doctorId,
  startTime,
  chiefComplaint,
  patientNotes
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        doctorId,
        startTime,
        chiefComplaint,
        patientNotes,
      }),
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to book appointment'
    );
  }

  return data;
}

export async function getPatientAppointments() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/patient`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load appointments'
    );
  }

  return data;
}

export async function getMyDoctorProfile() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/users/me/doctor-profile`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load doctor profile'
    );
  }

  return data;
}

export async function getDoctorAppointments(doctorId) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/doctor/${doctorId}`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load appointments'
    );
  }

  return data;
}

export async function createDoctorAvailability(
  doctorId,
  dayOfWeek,
  startTime,
  endTime
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/${doctorId}/availability`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        dayOfWeek,
        startTime,
        endTime,
      }),
    }
  );

  if (!response.ok) {
    let message = 'Failed to create availability';

    try {
      const data = await response.json();
      message = data.message || message;
    } catch {
      // Response has no JSON body.
    }

    throw new Error(message);
  }

  const text = await response.text();

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

export async function deleteDoctorAvailability(
  availabilityId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/availability/${availabilityId}`,
    {
      method: 'DELETE',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  if (!response.ok) {
    let message = 'Failed to deactivate availability';

    try {
      const data = await response.json();
      message = data.message || message;
    } catch {
      // Response has no JSON body.
    }

    throw new Error(message);
  }
}

export async function getDoctorLeaves(doctorId) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/${doctorId}/leave`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load doctor leave'
    );
  }

  return data;
}

export async function createDoctorLeave(
  doctorId,
  startDate,
  endDate,
  reason
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/${doctorId}/leave`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        startDate,
        endDate,
        reason,
      }),
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to create leave'
    );
  }

  return data;
}

export async function deleteDoctorLeave(
  doctorId,
  leaveId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/doctors/${doctorId}/leave/${leaveId}`,
    {
      method: 'DELETE',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  if (!response.ok) {
    let message = 'Failed to delete leave';

    try {
      const data = await response.json();
      message = data.message || message;
    } catch {
      // DELETE may return no response body.
    }

    throw new Error(message);
  }
}

export async function cancelAppointment(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/cancel`,
    {
      method: 'PATCH',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to cancel appointment'
    );
  }

  return data;
}

export async function rescheduleAppointment(
  appointmentId,
  startTime
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/reschedule`,
    {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        startTime,
      }),
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message ||
        'Failed to reschedule appointment'
    );
  }

  return data;
}

/* =========================================================
   ADMIN
   ========================================================= */

export async function getAdminUsers() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/admin/users`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load users'
    );
  }

  return data;
}

export async function activateUser(userId) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/admin/users/${userId}/activate`,
    {
      method: 'PATCH',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to activate user'
    );
  }

  return data;
}

export async function deactivateUser(userId) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/admin/users/${userId}/deactivate`,
    {
      method: 'PATCH',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to deactivate user'
    );
  }

  return data;
}

export async function getAdminDoctors() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/admin/doctors`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load doctors'
    );
  }

  return data;
}

export async function getAdminPatients() {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/admin/patients`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || 'Failed to load patients'
    );
  }

  return data;
}

/* =========================================================
   PRE-VISIT AI SUMMARY
   ========================================================= */

export async function generatePrevisitSummary(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/previsit-summary`,
    {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message ||
        'Failed to generate pre-visit summary'
    );
  }

  return data;
}

export async function getPrevisitSummary(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/previsit-summary`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message ||
        'Failed to load pre-visit summary'
    );
  }

  return data;
}

/* =========================================================
   PRESCRIPTION
   ========================================================= */

/*
 * Save prescription + clinical notes.
 *
 * Backend saves:
 * - prescription
 * - doctor_id
 * - patient_id
 * - clinical notes on appointment.doctor_notes
 */
export async function savePrescription(
  appointmentId,
  prescriptionText,
  clinicalNotes
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/prescription`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        prescriptionText,
        clinicalNotes,
      }),
    }
  );

  const text = await response.text();

  if (!response.ok) {
    let message =
      'Failed to save prescription.';

    try {
      const data = JSON.parse(text);

      message =
        data.message ||
        data.error ||
        message;
    } catch {
      if (text) {
        message = text;
      }
    }

    throw new Error(message);
  }

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

/*
 * Doctor loads an existing prescription.
 *
 * Used when refreshing the Post-Visit page.
 */
export async function getDoctorPrescription(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/prescription/doctor`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const text = await response.text();

  if (!response.ok) {
    let message =
      'Prescription not found.';

    try {
      const data = JSON.parse(text);

      message =
        data.message ||
        data.error ||
        message;
    } catch {
      if (text) {
        message = text;
      }
    }

    throw new Error(message);
  }

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

/*
 * Patient loads prescription.
 */
export async function getPrescription(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/prescription`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message ||
        'Failed to load prescription'
    );
  }

  return data;
}

/* =========================================================
   POST-VISIT AI SUMMARY
   ========================================================= */

export async function generatePostvisitSummary(
  appointmentId,
  notes,
  prescription
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/postvisit-summary`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        notes,
        prescription,
      }),
    }
  );

  const text = await response.text();

  if (!response.ok) {
    let message =
      'Failed to generate post-visit summary.';

    try {
      const data = JSON.parse(text);

      message =
        data.message ||
        data.error ||
        data.errorMessage ||
        message;
    } catch {
      if (text) {
        message = text;
      }
    }

    throw new Error(message);
  }

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

export async function getPostvisitSummary(
  appointmentId
) {
  const token = localStorage.getItem('accessToken');

  const response = await fetch(
    `${API_BASE_URL}/api/appointments/${appointmentId}/postvisit-summary`,
    {
      method: 'GET',
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );

  const text = await response.text();

  if (!response.ok) {
    let message =
      'Post-visit summary not found.';

    try {
      const data = JSON.parse(text);

      message =
        data.message ||
        data.error ||
        data.errorMessage ||
        message;
    } catch {
      if (text) {
        message = text;
      }
    }

    throw new Error(message);
  }

  if (!text) {
    return null;
  }

  return JSON.parse(text);
}

export async function getNotifications() {
  const token =
    localStorage.getItem('accessToken');

  const response =
    await fetch(
      `${API_BASE_URL}/api/notifications`,
      {
        method: 'GET',
        headers: {
          Authorization:
            `Bearer ${token}`,
        },
      }
    );

  const text =
    await response.text();

  if (!response.ok) {
    let message =
      'Failed to load notifications.';

    try {
      const data =
        JSON.parse(text);

      message =
        data.message ||
        data.error ||
        message;

    } catch {
      if (text) {
        message = text;
      }
    }

    throw new Error(message);
  }

  if (!text) {
    return [];
  }

  return JSON.parse(text);
}