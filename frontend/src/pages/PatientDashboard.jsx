import { useEffect, useState } from 'react';

import {
  getDoctors,
  getNotifications,
} from '../services/api';

import DoctorAvailability from './DoctorAvailability';
import MyAppointments from './MyAppointments';

function PatientDashboard({
  user,
  onLogout,
}) {

  const [doctors, setDoctors] =
    useState([]);

  const [notifications, setNotifications] =
    useState([]);

  const [selectedDoctor, setSelectedDoctor] =
    useState(null);

  const [showAppointments, setShowAppointments] =
    useState(false);

  const [loading, setLoading] =
    useState(true);

  const [loadingNotifications, setLoadingNotifications] =
    useState(true);

  const [error, setError] =
    useState('');

  const [notificationError, setNotificationError] =
    useState('');

  useEffect(() => {

    async function loadDashboard() {

      try {

        setLoading(true);
        setError('');

        const data =
          await getDoctors();

        setDoctors(data);

      } catch (error) {

        setError(
          error.message
        );

      } finally {

        setLoading(false);

      }
    }

    loadDashboard();

  }, []);

  useEffect(() => {

    async function loadNotifications() {

      try {

        setLoadingNotifications(true);
        setNotificationError('');

        const data =
          await getNotifications();

        setNotifications(
          Array.isArray(data)
            ? data
            : []
        );

      } catch (error) {

        setNotificationError(
          error.message
        );

      } finally {

        setLoadingNotifications(false);

      }
    }

    loadNotifications();

  }, []);

  if (showAppointments) {

    return (
      <MyAppointments
        onBack={() =>
          setShowAppointments(false)
        }
      />
    );

  }

  if (selectedDoctor) {

    return (
      <DoctorAvailability
        doctor={selectedDoctor}
        onBack={() =>
          setSelectedDoctor(null)
        }
      />
    );

  }

  return (

    <main className="dashboard-page">

      <header className="dashboard-header">

        <div>

          <h1>
            Welcome, {user.firstName}
          </h1>

          <p>
            Find a doctor and manage your
            appointments.
          </p>

        </div>

        <div className="dashboard-actions">

          <button
            type="button"
            className="appointments-button"
            onClick={() =>
              setShowAppointments(true)
            }
          >
            My Appointments
          </button>

          <button
            type="button"
            onClick={onLogout}
            className="logout-button"
          >
            Logout
          </button>

        </div>

      </header>


      <section
        className="doctors-section"
        style={{
          marginBottom: '24px',
        }}
      >

        <div className="section-header">

          <h2>
            Notifications
          </h2>

          <p>
            Important updates about your
            appointments.
          </p>

        </div>

        {loadingNotifications && (

          <p>
            Loading notifications...
          </p>

        )}

        {notificationError && (

          <p className="dashboard-error">
            {notificationError}
          </p>

        )}

        {!loadingNotifications &&
          !notificationError &&
          notifications.length === 0 && (

            <p>
              No notifications.
            </p>

          )}

        {!loadingNotifications &&
          notifications.length > 0 && (

            <div>

              {notifications.map(
                (notification) => (

                  <article
                    key={notification.id}
                    className="doctor-card"
                    style={{
                      marginBottom: '12px',
                    }}
                  >

                    <div className="doctor-info">

                      <h3>
                        {notification.subject ||
                          'Notification'}
                      </h3>

                      {notification.payload && (

                        <p>
                          {(() => {

                            try {

                              const payload =
                                JSON.parse(
                                  notification.payload
                                );

                              return (
                                payload.message ||
                                notification.payload
                              );

                            } catch {

                              return notification.payload;

                            }

                          })()}
                        </p>

                      )}

                      <small>
                        {notification.createdAt
                          ? new Date(
                              notification.createdAt
                            ).toLocaleString()
                          : ''}
                      </small>

                    </div>

                  </article>

                )
              )}

            </div>

          )}

      </section>


      <section className="doctors-section">

        <div className="section-header">

          <h2>
            Find a Doctor
          </h2>

          <p>
            Choose a doctor to view their
            availability.
          </p>

        </div>

        {loading && (

          <p>
            Loading doctors...
          </p>

        )}

        {error && (

          <p className="dashboard-error">
            {error}
          </p>

        )}

        {!loading &&
          !error &&
          doctors.length === 0 && (

            <p>
              No doctors are currently
              available.
            </p>

          )}

        {!loading &&
          !error &&
          doctors.length > 0 && (

            <div className="doctor-grid">

              {doctors.map(
                (doctor) => (

                  <article
                    key={doctor.id}
                    className="doctor-card"
                  >

                    <div className="doctor-avatar">

                      {doctor.firstName?.charAt(0)}

                    </div>

                    <div className="doctor-info">

                      <h3>
                        Dr. {doctor.firstName}{' '}
                        {doctor.lastName}
                      </h3>

                      <p className="specialization">

                        {doctor.specialization}

                      </p>

                      <p>

                        Consultation:{' '}
                        {doctor.consultationDurationMinutes}{' '}
                        minutes

                      </p>

                      <button
                        type="button"
                        className="view-doctor-button"
                        onClick={() =>
                          setSelectedDoctor(
                            doctor
                          )
                        }
                      >

                        View Availability

                      </button>

                    </div>

                  </article>

                )
              )}

            </div>

          )}

      </section>

    </main>

  );
}

export default PatientDashboard;
