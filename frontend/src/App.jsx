import { useState } from 'react';
import Login from './pages/Login';
import PatientDashboard from './pages/PatientDashboard';
import DoctorDashboard from './pages/DoctorDashboard';
import AdminDashboard from './pages/AdminDashboard';
import './App.css';

function App() {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('user');

    return savedUser ? JSON.parse(savedUser) : null;
  });

  function handleLogin(loggedInUser) {
    setUser(loggedInUser);
  }

  function handleLogout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');

    setUser(null);
  }

  if (!user) {
    return <Login onLogin={handleLogin} />;
  }

  if (user.role === 'PATIENT') {
    return (
      <PatientDashboard
        user={user}
        onLogout={handleLogout}
      />
    );
  }

  if (user.role === 'DOCTOR') {
    return (
      <DoctorDashboard
        user={user}
        onLogout={handleLogout}
      />
    );
  }

  if (user.role === 'ADMIN') {
    return (
      <AdminDashboard
        user={user}
        onLogout={handleLogout}
      />
    );
  }

  return (
    <main className="dashboard-page">
      <h1>Welcome, {user.firstName}</h1>

      <p>Logged in as {user.role}</p>

      <button
        type="button"
        onClick={handleLogout}
        className="logout-button"
      >
        Logout
      </button>
    </main>
  );
}

export default App;