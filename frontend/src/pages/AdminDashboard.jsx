import { useEffect, useState } from 'react';
import {
  getAdminUsers,
  getAdminDoctors,
  getAdminPatients,
} from '../services/api';
import AdminUsers from './AdminUsers';
import AdminDoctors from './AdminDoctors';
import AdminPatients from './AdminPatients';

function AdminDashboard({ user, onLogout }) {
  const [users, setUsers] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [patients, setPatients] = useState([]);

  const [showUsers, setShowUsers] = useState(false);
  const [showDoctors, setShowDoctors] = useState(false);
  const [showPatients, setShowPatients] = useState(false);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    async function loadDashboard() {
      try {
        setLoading(true);
        setError('');

        const [
          usersData,
          doctorsData,
          patientsData,
        ] = await Promise.all([
          getAdminUsers(),
          getAdminDoctors(),
          getAdminPatients(),
        ]);

        setUsers(usersData);
        setDoctors(doctorsData);
        setPatients(patientsData);
      } catch (error) {
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadDashboard();
  }, []);

  if (showUsers) {
    return (
      <AdminUsers
        onBack={() => setShowUsers(false)}
      />
    );
  }

  if (showDoctors) {
    return (
      <AdminDoctors
        onBack={() => setShowDoctors(false)}
      />
    );
  }

  if (showPatients) {
    return (
      <AdminPatients
        onBack={() => setShowPatients(false)}
      />
    );
  }

  return (
    <main className="admin-dashboard-page">
      <header className="admin-dashboard-header">
        <div>
          <h1>
            Welcome, {user.firstName}
          </h1>

          <p>
            Manage users and healthcare profiles.
          </p>
        </div>

        <button
          type="button"
          className="logout-button"
          onClick={onLogout}
        >
          Logout
        </button>
      </header>

      <section className="admin-dashboard-content">
        <div className="admin-section-header">
          <h2>Admin Dashboard</h2>

          <p>
            Overview of the healthcare appointment system.
          </p>
        </div>

        {loading && (
          <p>Loading dashboard...</p>
        )}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}

        {!loading && !error && (
          <>
            <div className="admin-stats-grid">
              <article className="admin-stat-card">
                <h3>Total Users</h3>

                <strong>
                  {users.length}
                </strong>
              </article>

              <article className="admin-stat-card">
                <h3>Total Doctors</h3>

                <strong>
                  {doctors.length}
                </strong>
              </article>

              <article className="admin-stat-card">
                <h3>Total Patients</h3>

                <strong>
                  {patients.length}
                </strong>
              </article>
            </div>

            <div className="admin-actions">
              <button
                type="button"
                className="admin-action-button"
                onClick={() => setShowUsers(true)}
              >
                User Management
              </button>

              <button
                type="button"
                className="admin-action-button"
                onClick={() => setShowDoctors(true)}
              >
                Doctor Management
              </button>

              <button
                type="button"
                className="admin-action-button"
                onClick={() => setShowPatients(true)}
              >
                Patient Management
              </button>
            </div>
          </>
        )}
      </section>
    </main>
  );
}

export default AdminDashboard;