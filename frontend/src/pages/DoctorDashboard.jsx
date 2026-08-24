import { useEffect, useState } from 'react';

import {
  getDoctorAppointments,
  getMyDoctorProfile,
} from '../services/api';

import DoctorAvailabilityManagement from './DoctorAvailabilityManagement';
import DoctorLeaveManagement from './DoctorLeaveManagement';
import PostVisit from './PostVisit';

function formatDateTime(dateTime) {
  if (!dateTime) {
    return '';
  }

  const date = new Date(dateTime);

  if (Number.isNaN(date.getTime())) {
    return dateTime;
  }

  return date.toLocaleString([], {
    dateStyle: 'medium',
    timeStyle: 'short',
  });
}

function DoctorDashboard({
  user,
  onLogout,
}) {
  const [profile, setProfile] = useState(null);

  const [appointments, setAppointments] =
    useState([]);

  const [showAvailability, setShowAvailability] =
    useState(false);

  const [showLeave, setShowLeave] =
    useState(false);

  const [selectedAppointment, setSelectedAppointment] =
    useState(null);

  const [loading, setLoading] =
    useState(true);

  const [error, setError] =
    useState('');

  /*
   * Load doctor profile first.
   *
   * We cannot rely on user.doctorId because
   * the logged-in user object does not necessarily
   * contain the doctor profile ID.
   */
  useEffect(() => {
    async function loadDashboard() {
      try {
        setLoading(true);
        setError('');

        const doctorProfile =
          await getMyDoctorProfile();

        const doctorAppointments =
          await getDoctorAppointments(
            doctorProfile.id
          );

        setProfile(doctorProfile);

        setAppointments(
          Array.isArray(doctorAppointments)
            ? doctorAppointments
            : []
        );

      } catch (error) {
        setError(
          error.message ||
          'Failed to load doctor dashboard.'
        );
      } finally {
        setLoading(false);
      }
    }

    loadDashboard();
  }, []);

  /*
   * Availability management screen.
   */
  if (
    showAvailability &&
    profile
  ) {
    return (
      <DoctorAvailabilityManagement
        doctorId={profile.id}
        onBack={() =>
          setShowAvailability(false)
        }
      />
    );
  }

  /*
   * Leave management screen.
   */
  if (
    showLeave &&
    profile
  ) {
    return (
      <DoctorLeaveManagement
        doctorId={profile.id}
        onBack={() =>
          setShowLeave(false)
        }
      />
    );
  }

  /*
   * Post-visit screen.
   */
  if (
    selectedAppointment
  ) {
    return (
      <PostVisit
        appointment={
          selectedAppointment
        }
        onBack={() =>
          setSelectedAppointment(null)
        }
      />
    );
  }

  function getStatusClass(status) {
    if (!status) {
      return '';
    }

    return `status-${status.toLowerCase()}`;
  }

  function isCancelled(status) {
    return status === 'CANCELLED';
  }

  function isCompleted(status) {
    return status === 'COMPLETED';
  }

  return (
    <main className="doctor-dashboard-page">

      {/* =========================
          HEADER
      ========================= */}

      <header className="doctor-dashboard-header">

        <div>
          <h1>
            Welcome, Dr. {user?.lastName}
          </h1>

          {profile && (
            <p>
              {profile.specialization}
            </p>
          )}
        </div>

        <div className="doctor-dashboard-actions">

          <button
            type="button"
            className="manage-availability-button"
            onClick={() =>
              setShowAvailability(true)
            }
          >
            Manage Availability
          </button>

          <button
            type="button"
            className="manage-availability-button"
            onClick={() =>
              setShowLeave(true)
            }
          >
            Manage Leave
          </button>

          <button
            type="button"
            className="logout-button"
            onClick={onLogout}
          >
            Logout
          </button>

        </div>

      </header>


      {/* =========================
          APPOINTMENTS
      ========================= */}

      <section className="doctor-dashboard-content">

        <div className="doctor-section-header">

          <h2>
            Appointments
          </h2>

          <p>
            View your scheduled patient
            appointments.
          </p>

        </div>


        {/* Loading */}

        {loading && (
          <p>
            Loading appointments...
          </p>
        )}


        {/* Error */}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}


        {/* No appointments */}

        {!loading &&
          !error &&
          appointments.length === 0 && (

            <div className="empty-appointments">

              <h2>
                No appointments
              </h2>

              <p>
                You currently have no scheduled
                appointments.
              </p>

            </div>

          )}


        {/* Appointment list */}

        {!loading &&
          !error &&
          appointments.length > 0 && (

            <div className="doctor-appointments-list">

              {appointments.map(
                (appointment) => (

                  <article
                    key={appointment.id}
                    className="doctor-appointment-card"
                  >

                    {/* Appointment header */}

                    <div className="appointment-card-header">

                      <div>

                        <h3>
                          Patient Appointment
                        </h3>

                        <p>
                          {formatDateTime(
                            appointment.startTime
                          )}
                        </p>

                      </div>


                      <span
                        className={
                          `appointment-status ${
                            getStatusClass(
                              appointment.status
                            )
                          }`
                        }
                      >
                        {appointment.status}
                      </span>

                    </div>


                    {/* Appointment details */}

                    <div className="appointment-details">

                      <div>

                        <strong>
                          Date & Time
                        </strong>

                        <p>
                          {formatDateTime(
                            appointment.startTime
                          )}
                        </p>

                      </div>


                      {appointment.endTime && (

                        <div>

                          <strong>
                            End Time
                          </strong>

                          <p>
                            {formatDateTime(
                              appointment.endTime
                            )}
                          </p>

                        </div>

                      )}


                      {appointment.chiefComplaint && (

                        <div>

                          <strong>
                            Chief Complaint
                          </strong>

                          <p>
                            {appointment.chiefComplaint}
                          </p>

                        </div>

                      )}


                      {appointment.patientNotes && (

                        <div>

                          <strong>
                            Patient Notes
                          </strong>

                          <p>
                            {appointment.patientNotes}
                          </p>

                        </div>

                      )}

                    </div>


                    {/* =========================
                        POST VISIT ACTION
                    ========================= */}

                    {!isCancelled(
                      appointment.status
                    ) && (

                      <div className="appointment-actions">

                        {!isCompleted(
                          appointment.status
                        ) && (

                          <button
                            type="button"
                            className="view-doctor-button"
                            onClick={() =>
                              setSelectedAppointment(
                                appointment
                              )
                            }
                          >
                            Complete Visit
                          </button>

                        )}


                        {isCompleted(
                          appointment.status
                        ) && (

                          <button
                            type="button"
                            className="view-doctor-button"
                            onClick={() =>
                              setSelectedAppointment(
                                appointment
                              )
                            }
                          >
                            View Post-Visit
                          </button>

                        )}

                      </div>

                    )}

                  </article>

                )
              )}

            </div>

          )}

      </section>

    </main>
  );
}

export default DoctorDashboard;