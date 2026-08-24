import { useEffect, useState } from 'react';
import {
  getDoctorLeaves,
  createDoctorLeave,
  deleteDoctorLeave,
} from '../services/api';

function DoctorLeaveManagement({
  doctorId,
  onBack,
}) {
  const [leaves, setLeaves] = useState([]);

  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [reason, setReason] = useState('');

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function loadLeaves() {
    try {
      setLoading(true);
      setError('');

      const data = await getDoctorLeaves(doctorId);

      setLeaves(data);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadLeaves();
  }, [doctorId]);

  async function handleCreateLeave(event) {
    event.preventDefault();

    setError('');
    setSuccess('');

    if (!startDate || !endDate) {
      setError('Please select both dates.');
      return;
    }

    if (startDate > endDate) {
      setError(
        'End date must be on or after the start date.'
      );
      return;
    }

    try {
      setSaving(true);

      await createDoctorLeave(
        doctorId,
        startDate,
        endDate,
        reason
      );

      setStartDate('');
      setEndDate('');
      setReason('');

      setSuccess('Leave added successfully.');

      await loadLeaves();
    } catch (error) {
      setError(error.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteLeave(leaveId) {
    setError('');
    setSuccess('');

    try {
      await deleteDoctorLeave(
        doctorId,
        leaveId
      );

      setSuccess('Leave removed successfully.');

      await loadLeaves();
    } catch (error) {
      setError(error.message);
    }
  }

  return (
    <main className="doctor-leave-page">
      <div className="doctor-leave-container">

        <header className="doctor-leave-header">
          <button
            type="button"
            className="doctor-leave-back-button"
            onClick={onBack}
          >
            ← Back
          </button>

          <div className="doctor-leave-title">
            <h1>Manage Leave</h1>

            <p>
              Add and manage dates when you are unavailable
              for appointments.
            </p>
          </div>
        </header>

        <section className="doctor-leave-content">

          <div className="doctor-leave-form-card">
            <div className="doctor-leave-card-header">
              <h2>Add Leave</h2>

              <p>
                Block dates when patients should not be
                able to book appointments.
              </p>
            </div>

            <form
              className="doctor-leave-form"
              onSubmit={handleCreateLeave}
            >

              <div className="doctor-leave-date-grid">

                <div className="doctor-leave-field">
                  <label htmlFor="startDate">
                    Start date
                  </label>

                  <input
                    id="startDate"
                    type="date"
                    value={startDate}
                    onChange={(event) =>
                      setStartDate(event.target.value)
                    }
                    required
                  />
                </div>

                <div className="doctor-leave-field">
                  <label htmlFor="endDate">
                    End date
                  </label>

                  <input
                    id="endDate"
                    type="date"
                    value={endDate}
                    onChange={(event) =>
                      setEndDate(event.target.value)
                    }
                    required
                  />
                </div>

              </div>

              <div className="doctor-leave-field">
                <label htmlFor="reason">
                  Reason
                </label>

                <textarea
                  id="reason"
                  value={reason}
                  onChange={(event) =>
                    setReason(event.target.value)
                  }
                  placeholder="Optional reason"
                  rows={4}
                />
              </div>

              {error && (
                <div className="doctor-leave-error">
                  {error}
                </div>
              )}

              {success && (
                <div className="doctor-leave-success">
                  {success}
                </div>
              )}

              <button
                type="submit"
                className="doctor-leave-submit-button"
                disabled={saving}
              >
                {saving
                  ? 'Adding...'
                  : 'Add Leave'}
              </button>

            </form>
          </div>

          <div className="doctor-leave-list-card">

            <div className="doctor-leave-card-header">
              <h2>Current Leave</h2>

              <p>
                Your currently scheduled unavailable dates.
              </p>
            </div>

            {loading && (
              <div className="doctor-leave-empty">
                <p>Loading leave...</p>
              </div>
            )}

            {!loading && leaves.length === 0 && (
              <div className="doctor-leave-empty">
                <h3>No scheduled leave</h3>

                <p>
                  You currently have no scheduled leave.
                </p>
              </div>
            )}

            {!loading && leaves.length > 0 && (
              <div className="doctor-leave-list">

                {leaves.map((leave) => (
                  <article
                    key={leave.id}
                    className="doctor-leave-item"
                  >
                    <div className="doctor-leave-item-info">

                      <h3>
                        {leave.startDate}
                        {' → '}
                        {leave.endDate}
                      </h3>

                      {leave.reason && (
                        <p>{leave.reason}</p>
                      )}

                    </div>

                    <button
                      type="button"
                      className="doctor-leave-remove-button"
                      onClick={() =>
                        handleDeleteLeave(leave.id)
                      }
                    >
                      Remove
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

export default DoctorLeaveManagement;