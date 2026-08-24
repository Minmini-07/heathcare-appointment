import { useState } from 'react';

function MedicationReminder({
  prescriptionItemId,
}) {

  const [time, setTime] =
    useState('08:00');

  const [startDate, setStartDate] =
    useState(
      new Date()
        .toISOString()
        .split('T')[0]
    );

  const [endDate, setEndDate] =
    useState('');

  const [message, setMessage] =
    useState('');

  async function saveReminder() {

    const token =
      localStorage.getItem('accessToken');

    const response = await fetch(
      'http://localhost:8085/api/medication-reminders',
      {
        method: 'POST',
        headers: {
          'Content-Type':
            'application/json',
          Authorization:
            `Bearer ${token}`,
        },
        body: JSON.stringify({
          prescriptionItemId,
          reminderTime: time,
          startDate,
          endDate:
            endDate || null,
        }),
      }
    );

    const data =
      await response.json();

    if (!response.ok) {
      setMessage(
        data.message ||
        'Failed to create reminder.'
      );
      return;
    }

    setMessage(
      'Medication reminder created.'
    );
  }

  return (
    <div className="appointment-detail">

      <h3>Medication Reminder</h3>

      <label>
        Reminder time
      </label>

      <input
        type="time"
        value={time}
        onChange={(e) =>
          setTime(e.target.value)
        }
      />

      <label>
        Start date
      </label>

      <input
        type="date"
        value={startDate}
        onChange={(e) =>
          setStartDate(e.target.value)
        }
      />

      <label>
        End date
      </label>

      <input
        type="date"
        value={endDate}
        onChange={(e) =>
          setEndDate(e.target.value)
        }
      />

      <button
        type="button"
        className="view-doctor-button"
        onClick={saveReminder}
      >
        Set Reminder
      </button>

      {message && (
        <p>{message}</p>
      )}

    </div>
  );
}

export default MedicationReminder;