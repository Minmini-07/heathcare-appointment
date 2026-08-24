import { useEffect, useState } from 'react';
import { getAdminPatients } from '../services/api';

function AdminPatients({ onBack }) {
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    async function loadPatients() {
      try {
        setLoading(true);
        setError('');

        const data = await getAdminPatients();

        setPatients(data);
      } catch (error) {
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadPatients();
  }, []);

  return (
    <main className="admin-patients-page">
      <header className="admin-page-header">
        <button
          type="button"
          className="back-button"
          onClick={onBack}
        >
          ← Back to Dashboard
        </button>

        <h1>Patient Management</h1>

        <p>
          View registered patients and their profile details.
        </p>
      </header>

      <section className="admin-patients-card">
        {loading && (
          <p>Loading patients...</p>
        )}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}

        {!loading &&
          !error &&
          patients.length === 0 && (
            <div className="empty-appointments">
              <h2>No patients found</h2>

              <p>
                There are currently no registered patients.
              </p>
            </div>
          )}

        {!loading &&
          !error &&
          patients.length > 0 && (
            <div className="admin-patients-list">
              {patients.map((patient) => (
                <article
                  key={patient.id}
                  className="admin-patient-card"
                >
                  <div className="admin-patient-main">
                    <div className="admin-patient-avatar">
                      {patient.firstName?.charAt(0)}
                    </div>

                    <div className="admin-patient-info">
                      <h2>
                        {patient.firstName}{' '}
                        {patient.lastName}
                      </h2>

                      <p>
                        {patient.email}
                      </p>

                      {patient.phone && (
                        <p>
                          Phone: {patient.phone}
                        </p>
                      )}
                    </div>
                  </div>

                  <div className="admin-patient-details">
                    <div>
                      <span>Profile Type</span>

                      <strong>
                        {patient.profileType ||
                          'Patient'}
                      </strong>
                    </div>

                    <div>
                      <span>Date of Birth</span>

                      <strong>
                        {patient.dateOfBirth ||
                          'Not provided'}
                      </strong>
                    </div>

                    <div>
                      <span>Gender</span>

                      <strong>
                        {patient.gender ||
                          'Not provided'}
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

export default AdminPatients;