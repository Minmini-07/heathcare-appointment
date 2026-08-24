import { useEffect, useState } from 'react';
import {
  getDoctorAvailability,
  createDoctorAvailability,
  deleteDoctorAvailability,
} from '../services/api';

const DAYS = [
  { value: 1, label: 'Monday' },
  { value: 2, label: 'Tuesday' },
  { value: 3, label: 'Wednesday' },
  { value: 4, label: 'Thursday' },
  { value: 5, label: 'Friday' },
  { value: 6, label: 'Saturday' },
  { value: 7, label: 'Sunday' },
];

function DoctorAvailabilityManagement({
  doctorId,
  onBack,
}) {
  const [availability, setAvailability] = useState([]);

  const [dayOfWeek, setDayOfWeek] = useState('1');
  const [startTime, setStartTime] = useState('09:00');
  const [endTime, setEndTime] = useState('18:00');

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function loadAvailability() {
    try {
      setLoading(true);
      setError('');

      const data = await getDoctorAvailability(doctorId);

      setAvailability(data);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAvailability();
  }, [doctorId]);

  async function handleAddAvailability(event) {
    event.preventDefault();

    setError('');
    setSuccess('');

    if (startTime >= endTime) {
      setError('End time must be after start time.');
      return;
    }

    try {
      setSaving(true);

      await createDoctorAvailability(
        doctorId,
        Number(dayOfWeek),
        startTime,
        endTime
      );

      setSuccess('Availability added successfully.');

      await loadAvailability();
    } catch (error) {
      setError(error.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteAvailability(
    availabilityId
  ) {
    setError('');
    setSuccess('');

    try {
      await deleteDoctorAvailability(
        availabilityId
      );

      setSuccess(
        'Availability deactivated successfully.'
      );

      await loadAvailability();
    } catch (error) {
      setError(error.message);
    }
  }

  function getDayName(day) {
    const foundDay = DAYS.find(
      (item) => item.value === day
    );

    return foundDay
      ? foundDay.label
      : `Day ${day}`;
  }

  return (
    <main className="doctor-availability-page">
      <div className="doctor-availability-container">

        <header className="doctor-availability-header">

          <button
            type="button"
            className="doctor-availability-back-button"
            onClick={onBack}
          >
            ← Back
          </button>

          <div className="doctor-availability-title">
            <h1>Manage Availability</h1>

            <p>
              Set the times when patients can book
              appointments with you.
            </p>
          </div>

        </header>

        <section className="doctor-availability-content">

          {/* Add Availability */}

          <div className="doctor-availability-form-card">

            <div className="doctor-availability-card-header">
              <h2>Add Availability</h2>

              <p>
                Set the days and hours when you are
                available for appointments.
              </p>
            </div>

            <form
              className="doctor-availability-form"
              onSubmit={handleAddAvailability}
            >

              <div className="doctor-availability-field">
                <label htmlFor="dayOfWeek">
                  Day
                </label>

                <select
                  id="dayOfWeek"
                  value={dayOfWeek}
                  onChange={(event) =>
                    setDayOfWeek(event.target.value)
                  }
                >
                  {DAYS.map((day) => (
                    <option
                      key={day.value}
                      value={day.value}
                    >
                      {day.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="doctor-availability-time-grid">

                <div className="doctor-availability-field">
                  <label htmlFor="startTime">
                    Start time
                  </label>

                  <input
                    id="startTime"
                    type="time"
                    value={startTime}
                    onChange={(event) =>
                      setStartTime(event.target.value)
                    }
                    required
                  />
                </div>

                <div className="doctor-availability-field">
                  <label htmlFor="endTime">
                    End time
                  </label>

                  <input
                    id="endTime"
                    type="time"
                    value={endTime}
                    onChange={(event) =>
                      setEndTime(event.target.value)
                    }
                    required
                  />
                </div>

              </div>

              {error && (
                <div className="doctor-availability-error">
                  {error}
                </div>
              )}

              {success && (
                <div className="doctor-availability-success">
                  {success}
                </div>
              )}

              <button
                type="submit"
                className="doctor-availability-submit-button"
                disabled={saving}
              >
                {saving
                  ? 'Adding...'
                  : 'Add Availability'}
              </button>

            </form>

          </div>

          {/* Current Availability */}

          <div className="doctor-availability-list-card">

            <div className="doctor-availability-card-header">
              <h2>Current Availability</h2>

              <p>
                Your active appointment availability.
              </p>
            </div>

            {loading && (
              <div className="doctor-availability-empty">
                <p>Loading availability...</p>
              </div>
            )}

            {!loading &&
              availability.length === 0 && (
                <div className="doctor-availability-empty">
                  <h3>No availability configured</h3>

                  <p>
                    Add an availability slot to allow
                    patients to book appointments.
                  </p>
                </div>
              )}

            {!loading &&
              availability.length > 0 && (
                <div className="doctor-availability-list">

                  {availability.map((slot) => (
                    <article
                      key={slot.id}
                      className="doctor-availability-item"
                    >

                      <div className="doctor-availability-item-info">

                        <h3>
                          {getDayName(
                            slot.dayOfWeek
                          )}
                        </h3>

                        <p>
                          {slot.startTime}
                          {' – '}
                          {slot.endTime}
                        </p>

                      </div>

                      <button
                        type="button"
                        className="doctor-availability-deactivate-button"
                        onClick={() =>
                          handleDeleteAvailability(
                            slot.id
                          )
                        }
                        disabled={!slot.active}
                      >
                        {slot.active
                          ? 'Deactivate'
                          : 'Inactive'}
                      </button>

                    </article>
                  ))}

                </div>
              )}

          </div>

        </section>

      </div>
    </main>
  );
}

export default DoctorAvailabilityManagement;