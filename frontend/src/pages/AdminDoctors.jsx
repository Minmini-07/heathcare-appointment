import { useEffect, useState } from 'react';
import { getAdminDoctors } from '../services/api';

function AdminDoctors({ onBack }) {
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    async function loadDoctors() {
      try {
        setLoading(true);
        setError('');

        const data = await getAdminDoctors();

        setDoctors(data);
      } catch (error) {
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadDoctors();
  }, []);

  return (
    <main className="admin-doctors-page">
      <header className="admin-page-header">
        <button
          type="button"
          className="back-button"
          onClick={onBack}
        >
          ← Back to Dashboard
        </button>

        <h1>Doctor Management</h1>

        <p>
          View registered doctors and their professional details.
        </p>
      </header>

      <section className="admin-doctors-card">
        {loading && (
          <p>Loading doctors...</p>
        )}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}

        {!loading &&
          !error &&
          doctors.length === 0 && (
            <div className="empty-appointments">
              <h2>No doctors found</h2>

              <p>
                There are currently no registered doctors.
              </p>
            </div>
          )}

        {!loading &&
          !error &&
          doctors.length > 0 && (
            <div className="admin-doctors-list">
              {doctors.map((doctor) => (
                <article
                  key={doctor.id}
                  className="admin-doctor-card"
                >
                  <div className="admin-doctor-main">
                    <div className="admin-doctor-avatar">
                      {doctor.firstName?.charAt(0)}
                    </div>

                    <div className="admin-doctor-info">
                      <h2>
                        Dr. {doctor.firstName}{' '}
                        {doctor.lastName}
                      </h2>

                      <p className="admin-doctor-specialization">
                        {doctor.specialization ||
                          'Specialization not provided'}
                      </p>

                      <p>
                        {doctor.email}
                      </p>

                      {doctor.phone && (
                        <p>
                          Phone: {doctor.phone}
                        </p>
                      )}
                    </div>
                  </div>

                  <div className="admin-doctor-details">
                    <div>
                      <span>License Number</span>

                      <strong>
                        {doctor.licenseNumber ||
                          'Not provided'}
                      </strong>
                    </div>

                    <div>
                      <span>Consultation</span>

                      <strong>
                        {doctor.consultationDurationMinutes
                          ? `${doctor.consultationDurationMinutes} min`
                          : 'Not provided'}
                      </strong>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
      </section>
    </main>
  );
}

export default AdminDoctors;