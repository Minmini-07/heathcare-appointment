import { useEffect, useMemo, useState } from 'react';
import {
  createAppointment,
  getDoctorAvailability,
} from '../services/api';

const DAYS = {
  1: 'Monday',
  2: 'Tuesday',
  3: 'Wednesday',
  4: 'Thursday',
  5: 'Friday',
  6: 'Saturday',
  7: 'Sunday',
};

function formatDate(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
}

function getDayOfWeek(dateString) {
  const date = new Date(`${dateString}T00:00:00`);
  const day = date.getDay();

  return day === 0 ? 7 : day;
}

function generateSlots(startTime, endTime, duration) {
  const slots = [];

  const [startHour, startMinute] = startTime
    .split(':')
    .map(Number);

  const [endHour, endMinute] = endTime
    .split(':')
    .map(Number);

  let currentMinutes =
    startHour * 60 + startMinute;

  const endMinutes =
    endHour * 60 + endMinute;

  while (currentMinutes + duration <= endMinutes) {
    const hours = Math.floor(currentMinutes / 60);
    const minutes = currentMinutes % 60;

    slots.push(
      `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}`
    );

    currentMinutes += duration;
  }

  return slots;
}

function DoctorAvailability({ doctor, onBack }) {
  const [availability, setAvailability] = useState([]);
  const [selectedDate, setSelectedDate] = useState('');
  const [selectedTime, setSelectedTime] = useState('');
  const [chiefComplaint, setChiefComplaint] = useState('');
  const [patientNotes, setPatientNotes] = useState('');
  const [loading, setLoading] = useState(true);
  const [booking, setBooking] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(null);

  const today = formatDate(new Date());

  useEffect(() => {
    async function loadAvailability() {
      try {
        setLoading(true);
        setError('');

        const data =
          await getDoctorAvailability(doctor.id);

        setAvailability(
          data.filter((slot) => slot.active)
        );
      } catch (error) {
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadAvailability();
  }, [doctor.id]);

  const selectedDay = selectedDate
    ? getDayOfWeek(selectedDate)
    : null;

  const availableSlots = useMemo(() => {
    if (!selectedDay) {
      return [];
    }

    const dayAvailability = availability.filter(
      (slot) => slot.dayOfWeek === selectedDay
    );

    const slots = [];

    for (const availabilitySlot of dayAvailability) {
      slots.push(
        ...generateSlots(
          availabilitySlot.startTime,
          availabilitySlot.endTime,
          doctor.consultationDurationMinutes
        )
      );
    }

    return slots;
  }, [
    availability,
    selectedDay,
    doctor.consultationDurationMinutes,
  ]);

  async function handleBooking(event) {
    event.preventDefault();

    setError('');
    setSuccess(null);

    if (!selectedDate || !selectedTime) {
      setError('Please select a date and time.');
      return;
    }

    try {
      setBooking(true);

      const startTime =
        `${selectedDate}T${selectedTime}:00`;

      const appointment =
        await createAppointment(
          doctor.id,
          startTime,
          chiefComplaint,
          patientNotes
        );

      setSuccess(appointment);
      setSelectedTime('');
      setChiefComplaint('');
      setPatientNotes('');
    } catch (error) {
      setError(error.message);
    } finally {
      setBooking(false);
    }
  }

  if (success) {
    return (
      <main className="availability-page">
        <section className="availability-card">
          <div className="booking-success">
            <h1>Appointment Booked!</h1>

            <p>
              Your appointment has been successfully
              booked with Dr. {doctor.firstName}{' '}
              {doctor.lastName}.
            </p>

            <p>
              <strong>Date:</strong>{' '}
              {selectedDate}
            </p>

            <p>
              <strong>Time:</strong>{' '}
              {success.startTime
                ?.split('T')[1]
                ?.slice(0, 5)}
            </p>

            <button
              type="button"
              className="back-button"
              onClick={onBack}
            >
              Back to Doctors
            </button>
          </div>
        </section>
      </main>
    );
  }

  return (
    <main className="availability-page">
      <button
        type="button"
        className="back-button"
        onClick={onBack}
      >
        ← Back to Doctors
      </button>

      <section className="availability-card">
        <div className="doctor-header">
          <div className="doctor-avatar">
            {doctor.firstName?.charAt(0)}
          </div>

          <div>
            <h1>
              Dr. {doctor.firstName} {doctor.lastName}
            </h1>

            <p className="specialization">
              {doctor.specialization}
            </p>

            <p>
              Consultation:{' '}
              {doctor.consultationDurationMinutes}{' '}
              minutes
            </p>
          </div>
        </div>

        {loading && (
          <p>Loading availability...</p>
        )}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}

        {!loading && !error && (
          <form
            className="booking-form"
            onSubmit={handleBooking}
          >
            <div className="availability-section">
              <h2>Select a Date</h2>

              <input
                type="date"
                min={today}
                value={selectedDate}
                onChange={(event) => {
                  setSelectedDate(event.target.value);
                  setSelectedTime('');
                  setError('');
                }}
              />
            </div>

            {selectedDate && (
              <div className="availability-section">
                <h2>
                  Available Times —{' '}
                  {DAYS[selectedDay]}
                </h2>

                {availableSlots.length === 0 && (
                  <p>
                    This doctor has no availability
                    on this day.
                  </p>
                )}

                {availableSlots.length > 0 && (
                  <div className="slot-grid">
                    {availableSlots.map((time) => (
                      <button
                        key={time}
                        type="button"
                        className={
                          selectedTime === time
                            ? 'slot-button selected'
                            : 'slot-button'
                        }
                        onClick={() => {
                          setSelectedTime(time);
                          setError('');
                        }}
                      >
                        {time}
                      </button>
                    ))}
                  </div>
                )}
              </div>
            )}

            {selectedTime && (
              <div className="availability-section">
                <h2>Appointment Details</h2>

                <div className="form-group">
                  <label htmlFor="chiefComplaint">
                    Chief Complaint
                  </label>

                  <textarea
                    id="chiefComplaint"
                    value={chiefComplaint}
                    onChange={(event) =>
                      setChiefComplaint(
                        event.target.value
                      )
                    }
                    maxLength={2000}
                    placeholder="Briefly describe the reason for your appointment"
                  />
                </div>

                <div className="form-group">
                  <label htmlFor="patientNotes">
                    Additional Notes
                  </label>

                  <textarea
                    id="patientNotes"
                    value={patientNotes}
                    onChange={(event) =>
                      setPatientNotes(
                        event.target.value
                      )
                    }
                    maxLength={5000}
                    placeholder="Anything else you'd like the doctor to know?"
                  />
                </div>

                <button
                  type="submit"
                  className="book-button"
                  disabled={booking}
                >
                  {booking
                    ? 'Booking...'
                    : 'Book Appointment'}
                </button>
              </div>
            )}
          </form>
        )}
      </section>
    </main>
  );
}

export default DoctorAvailability;