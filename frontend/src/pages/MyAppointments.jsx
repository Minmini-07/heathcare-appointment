import {
  useEffect,
  useState,
} from 'react';

import {
  getPatientAppointments,
  cancelAppointment,
  getPrescription,
} from '../services/api';

function formatDateTime(dateTime) {

  if (!dateTime) {
    return '';
  }

  const date =
    new Date(dateTime);

  return date.toLocaleString([], {
    dateStyle: 'medium',
    timeStyle: 'short',
  });
}

function MyAppointments({ onBack }) {

  const [appointments, setAppointments] =
    useState([]);

  const [loading, setLoading] =
    useState(true);

  const [cancellingId, setCancellingId] =
    useState(null);

  const [loadingPrescriptionId, setLoadingPrescriptionId] =
    useState(null);

  const [prescriptions, setPrescriptions] =
    useState({});

  const [error, setError] =
    useState('');

  const [success, setSuccess] =
    useState('');

  async function loadAppointments() {

    try {

      setLoading(true);
      setError('');

      const data =
        await getPatientAppointments();

      setAppointments(data);

    } catch (error) {

      setError(error.message);

    } finally {

      setLoading(false);

    }
  }

  useEffect(() => {

    loadAppointments();

  }, []);

  async function handleCancel(
    appointmentId
  ) {

    const confirmed =
      window.confirm(
        'Are you sure you want to cancel this appointment?'
      );

    if (!confirmed) {
      return;
    }

    try {

      setCancellingId(
        appointmentId
      );

      setError('');
      setSuccess('');

      await cancelAppointment(
        appointmentId
      );

      setSuccess(
        'Appointment cancelled successfully.'
      );

      await loadAppointments();

    } catch (error) {

      setError(error.message);

    } finally {

      setCancellingId(null);

    }
  }

  async function handleViewPrescription(
    appointmentId
  ) {

    try {

      setLoadingPrescriptionId(
        appointmentId
      );

      setError('');

      const data =
        await getPrescription(
          appointmentId
        );

      setPrescriptions(
        (previous) => ({
          ...previous,
          [appointmentId]: data,
        })
      );

    } catch (error) {

      setError(
        error.message
      );

    } finally {

      setLoadingPrescriptionId(
        null
      );

    }
  }

  return (

    <main className="appointments-page">

      <button
        type="button"
        className="back-button"
        onClick={onBack}
      >
        ← Back to Dashboard
      </button>

      <section className="appointments-card">

        <div className="appointments-header">

          <h1>
            My Appointments
          </h1>

          <p>
            View your upcoming and past
            appointments.
          </p>

        </div>

        {loading && (

          <p>
            Loading appointments...
          </p>

        )}

        {error && (

          <p className="dashboard-error">
            {error}
          </p>

        )}

        {success && (

          <p className="availability-success">
            {success}
          </p>

        )}

        {!loading &&
          !error &&
          appointments.length === 0 && (

            <div className="empty-appointments">

              <h2>
                No appointments yet
              </h2>

              <p>
                Your booked appointments
                will appear here.
              </p>

            </div>

          )}

        {!loading &&
          !error &&
          appointments.length > 0 && (

            <div className="appointments-list">

              {appointments.map(
                (appointment) => {

                  const isCancelled =
                    appointment.status ===
                    'CANCELLED';

                  const isCompleted =
                    appointment.status ===
                    'COMPLETED';

                  const prescription =
                    prescriptions[
                      appointment.id
                    ];

                  return (

                    <article
                      key={appointment.id}
                      className="appointment-card"
                    >

                      <div className="appointment-main">

                        <div>

                          <h2>
                            Appointment
                          </h2>

                          <p>
                            <strong>
                              Date & Time:
                            </strong>{' '}
                            {formatDateTime(
                              appointment.startTime
                            )}
                          </p>

                          <p>
                            <strong>
                              Status:
                            </strong>{' '}
                            {appointment.status}
                          </p>

                        </div>

                      </div>

                      {appointment.chiefComplaint && (

                        <div className="appointment-detail">

                          <strong>
                            Chief Complaint
                          </strong>

                          <p>
                            {
                              appointment.chiefComplaint
                            }
                          </p>

                        </div>

                      )}

                      {appointment.patientNotes && (

                        <div className="appointment-detail">

                          <strong>
                            Notes
                          </strong>

                          <p>
                            {
                              appointment.patientNotes
                            }
                          </p>

                        </div>

                      )}

                      {isCompleted && (

                        <div
                          className="appointment-detail"
                          style={{
                            marginTop: '16px',
                          }}
                        >

                          <strong>
                            Post-Visit Summary
                          </strong>

                          <p>
                            Your doctor has
                            completed this visit.
                          </p>

                        </div>

                      )}

                      {isCompleted && (

                        <div
                          style={{
                            marginTop: '12px',
                          }}
                        >

                          {!prescription && (

                            <button
                              type="button"
                              className="view-doctor-button"
                              disabled={
                                loadingPrescriptionId ===
                                appointment.id
                              }
                              onClick={() =>
                                handleViewPrescription(
                                  appointment.id
                                )
                              }
                            >
                              {loadingPrescriptionId ===
                              appointment.id
                                ? 'Loading...'
                                : 'View Prescription'}
                            </button>

                          )}

                        </div>

                      )}

                      {prescription && (

                        <div
                          className="appointment-detail"
                          style={{
                            marginTop: '16px',
                          }}
                        >

                          <strong>
                            Prescription
                          </strong>

                          <p
                            style={{
                              whiteSpace:
                                'pre-wrap',
                            }}
                          >
                            {
                              prescription
                                .prescriptionText
                            }
                          </p>

                        </div>

                      )}

                      {!isCancelled && (

                        <button
                          type="button"
                          className="cancel-appointment-button"
                          disabled={
                            cancellingId ===
                            appointment.id
                          }
                          onClick={() =>
                            handleCancel(
                              appointment.id
                            )
                          }
                        >

                          {cancellingId ===
                          appointment.id
                            ? 'Cancelling...'
                            : 'Cancel Appointment'}

                        </button>

                      )}

                    </article>

                  );

                }
              )}

            </div>

          )}

      </section>

    </main>

  );
}

export default MyAppointments;