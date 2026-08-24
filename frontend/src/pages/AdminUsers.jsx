import { useEffect, useState } from 'react';
import {
  getAdminUsers,
  activateUser,
  deactivateUser,
} from '../services/api';

function AdminUsers({ onBack }) {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [processingId, setProcessingId] = useState(null);
  const [error, setError] = useState('');

  async function loadUsers() {
    try {
      setLoading(true);
      setError('');

      const data = await getAdminUsers();

      setUsers(data);
    } catch (error) {
      setError(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  async function handleToggleUser(user) {
    try {
      setProcessingId(user.id);
      setError('');

      if (user.active) {
        await deactivateUser(user.id);
      } else {
        await activateUser(user.id);
      }

      await loadUsers();
    } catch (error) {
      setError(error.message);
    } finally {
      setProcessingId(null);
    }
  }

  return (
    <main className="admin-users-page">
      <header className="admin-page-header">
        <button
          type="button"
          className="back-button"
          onClick={onBack}
        >
          ← Back to Dashboard
        </button>

        <h1>User Management</h1>

        <p>
          View and manage registered users.
        </p>
      </header>

      <section className="admin-users-card">
        {loading && (
          <p>Loading users...</p>
        )}

        {error && (
          <p className="dashboard-error">
            {error}
          </p>
        )}

        {!loading &&
          !error &&
          users.length === 0 && (
            <div className="empty-appointments">
              <h2>No users found</h2>

              <p>
                There are currently no registered users.
              </p>
            </div>
          )}

        {!loading &&
          !error &&
          users.length > 0 && (
            <div className="admin-users-list">
              {users.map((user) => (
                <article
                  key={user.id}
                  className="admin-user-card"
                >
                  <div className="admin-user-info">
                    <h2>
                      {user.firstName}{' '}
                      {user.lastName}
                    </h2>

                    <p>
                      {user.email}
                    </p>

                    <div className="admin-user-meta">
                      <span>
                        Role: {user.role}
                      </span>

                      <span
                        className={
                          user.active
                            ? 'user-status-active'
                            : 'user-status-inactive'
                        }
                      >
                        {user.active
                          ? 'Active'
                          : 'Inactive'}
                      </span>
                    </div>
                  </div>

                  <button
                    type="button"
                    className={
                      user.active
                        ? 'deactivate-user-button'
                        : 'activate-user-button'
                    }
                    disabled={
                      processingId === user.id
                    }
                    onClick={() =>
                      handleToggleUser(user)
                    }
                  >
                    {processingId === user.id
                      ? 'Updating...'
                      : user.active
                        ? 'Deactivate'
                        : 'Activate'}
                  </button>
                </article>
              ))}
            </div>
          )}
      </section>
    </main>
  );
}

export default AdminUsers;