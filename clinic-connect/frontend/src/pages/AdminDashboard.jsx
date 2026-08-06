import React, { useState, useEffect } from 'react';
import { api } from '../services/api';

export const AdminDashboard = ({ activeTab }) => {
  const [stats, setStats] = useState(null);
  const [pendingDoctors, setPendingDoctors] = useState([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    loadStats();
    loadPendingDoctors();
  }, []);

  const loadStats = async () => {
    try {
      const data = await api.getAdminStats();
      setStats(data);
    } catch (err) {
      console.error(err);
    }
  };

  const loadPendingDoctors = async () => {
    try {
      const data = await api.getPendingDoctors();
      setPendingDoctors(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleApprove = async (doctorId) => {
    try {
      await api.approveDoctor(doctorId);
      setMessage('Doctor registration approved!');
      loadPendingDoctors();
      loadStats();
    } catch (err) {
      setError(err.message || 'Approval failed.');
    }
  };

  if (activeTab === 'admin-approvals') {
    return (
      <div className="container">
        <h2 style={{ marginBottom: '1.5rem', fontWeight: 800 }}>✅ Pending Doctor Approvals</h2>
        {message && <div className="alert alert-success">{message}</div>}
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="card">
          {pendingDoctors.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No pending doctor/clinic approval requests.</p>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Doctor Name</th>
                    <th>Specialization</th>
                    <th>Clinic</th>
                    <th>Fee</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {pendingDoctors.map((doc) => (
                    <tr key={doc.id}>
                      <td style={{ fontWeight: 700 }}>{doc.user.name} ({doc.user.email})</td>
                      <td>{doc.specialization}</td>
                      <td>{doc.clinic ? doc.clinic.name : 'N/A'}</td>
                      <td>₹{doc.consultationFee}</td>
                      <td>
                        <button
                          className="btn btn-success btn-sm"
                          onClick={() => handleApprove(doc.id)}
                        >
                          Approve Registration
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div style={{ marginBottom: '1.5rem' }}>
        <h2 style={{ fontWeight: 800, fontSize: '1.75rem' }}>📊 Platform Administration & Metrics</h2>
        <p style={{ color: 'var(--text-muted)' }}>Real-time overview of ClinicConnect platform</p>
      </div>

      {stats && (
        <div className="grid-4">
          <div className="card" style={{ borderTop: '4px solid var(--primary)' }}>
            <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 700 }}>TOTAL USERS</div>
            <div style={{ fontSize: '2rem', fontWeight: 800, marginTop: '0.25rem' }}>{stats.totalUsers}</div>
          </div>
          <div className="card" style={{ borderTop: '4px solid var(--secondary)' }}>
            <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 700 }}>ACTIVE CLINICS</div>
            <div style={{ fontSize: '2rem', fontWeight: 800, marginTop: '0.25rem' }}>{stats.totalClinics}</div>
          </div>
          <div className="card" style={{ borderTop: '4px solid var(--accent)' }}>
            <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 700 }}>DOCTORS</div>
            <div style={{ fontSize: '2rem', fontWeight: 800, marginTop: '0.25rem' }}>{stats.approvedDoctors}</div>
          </div>
          <div className="card" style={{ borderTop: '4px solid #10b981' }}>
            <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', fontWeight: 700 }}>TOTAL APPOINTMENTS</div>
            <div style={{ fontSize: '2rem', fontWeight: 800, marginTop: '0.25rem' }}>{stats.totalAppointments}</div>
          </div>
        </div>
      )}

      <div className="card" style={{ marginTop: '2rem' }}>
        <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1rem' }}>Key Interview Architectural Highlights</h3>
        <ul style={{ paddingLeft: '1.25rem', color: 'var(--text-muted)', lineHeight: '1.8' }}>
          <li><strong>Architecture:</strong> Spring Boot 3 REST API + Spring Data JPA + React Vite frontend.</li>
          <li><strong>Concurrency Protection:</strong> Uses `@Transactional` + `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`) on the `slots` table to prevent simultaneous double booking.</li>
          <li><strong>Waitlist Engine:</strong> When an appointment is cancelled, the system automatically locates the next patient on the waitlist for that doctor & date, auto-notifying/promoting them.</li>
          <li><strong>Multi-Clinic Support:</strong> Enables independent clinics to register their custom profile and schedule without central dependency.</li>
        </ul>
      </div>
    </div>
  );
};
