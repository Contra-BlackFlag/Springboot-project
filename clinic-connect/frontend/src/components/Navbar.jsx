import React from 'react';
import { useAuth } from '../context/AuthContext';

export const Navbar = ({ activeTab, setActiveTab }) => {
  const { user, logout } = useAuth();

  return (
    <nav className="navbar">
      <div className="brand">
        <div className="brand-icon">🩺</div>
        <div>ClinicConnect</div>
      </div>

      <div className="nav-links">
        {user ? (
          <>
            {user.role === 'PATIENT' && (
              <>
                <button
                  className={`nav-item ${activeTab === 'search' ? 'active' : ''}`}
                  onClick={() => setActiveTab('search')}
                >
                  🔍 Search Doctors
                </button>
                <button
                  className={`nav-item ${activeTab === 'appointments' ? 'active' : ''}`}
                  onClick={() => setActiveTab('appointments')}
                >
                  📅 My Appointments
                </button>
                <button
                  className={`nav-item ${activeTab === 'waitlist' ? 'active' : ''}`}
                  onClick={() => setActiveTab('waitlist')}
                >
                  ⏳ My Waitlist
                </button>
              </>
            )}

            {user.role === 'DOCTOR' && (
              <>
                <button
                  className={`nav-item ${activeTab === 'schedule' ? 'active' : ''}`}
                  onClick={() => setActiveTab('schedule')}
                >
                  🕒 Manage Schedule
                </button>
                <button
                  className={`nav-item ${activeTab === 'doctor-appointments' ? 'active' : ''}`}
                  onClick={() => setActiveTab('doctor-appointments')}
                >
                  📋 Appointments History
                </button>
              </>
            )}

            {user.role === 'ADMIN' && (
              <>
                <button
                  className={`nav-item ${activeTab === 'admin-dashboard' ? 'active' : ''}`}
                  onClick={() => setActiveTab('admin-dashboard')}
                >
                  📊 Platform Metrics
                </button>
                <button
                  className={`nav-item ${activeTab === 'admin-approvals' ? 'active' : ''}`}
                  onClick={() => setActiveTab('admin-approvals')}
                >
                  ✅ Doctor Approvals
                </button>
              </>
            )}

            <div className="user-badge">
              <span className={`role-pill role-${user.role}`}>{user.role}</span>
              <span style={{ fontWeight: 600, fontSize: '0.9rem' }}>{user.name}</span>
              <button className="btn btn-secondary btn-sm" onClick={logout}>
                Logout
              </button>
            </div>
          </>
        ) : (
          <div>Welcome to Multi-Clinic Booking</div>
        )}
      </div>
    </nav>
  );
};
