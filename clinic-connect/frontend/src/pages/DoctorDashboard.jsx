import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../services/api';

export const DoctorDashboard = ({ activeTab }) => {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState([]);
  const [date, setDate] = useState(new Date().toISOString().split('T')[0]);
  const [startTime, setStartTime] = useState('10:00');
  const [endTime, setEndTime] = useState('13:00');
  const [duration, setDuration] = useState('30');
  const [existingSlots, setExistingSlots] = useState([]);

  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (user && user.doctorId) {
      loadAppointments();
      loadExistingSlots();
    }
  }, [user, date]);

  const loadAppointments = async () => {
    try {
      const data = await api.getDoctorAppointments(user.doctorId);
      setAppointments(data);
    } catch (err) {
      console.error(err);
    }
  };

  const loadExistingSlots = async () => {
    try {
      const data = await api.getDoctorSlots(user.doctorId, date);
      setExistingSlots(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleCreateBulkSlots = async (e) => {
    e.preventDefault();
    setMessage('');
    setError('');
    setLoading(true);
    try {
      const created = await api.createBulkSlots(
        user.doctorId,
        date,
        `${startTime}:00`,
        `${endTime}:00`,
        parseInt(duration)
      );
      setMessage(`✅ Generated ${created.length} new available consultation slots for ${date}!`);
      loadExistingSlots();
    } catch (err) {
      setError(err.message || 'Failed to generate schedule.');
    } finally {
      setLoading(false);
    }
  };

  const handleMarkComplete = async (id) => {
    try {
      await api.completeAppointment(id);
      setMessage('Appointment marked as COMPLETED.');
      loadAppointments();
    } catch (err) {
      setError(err.message || 'Failed to update appointment.');
    }
  };

  const handleCancelAppointment = async (id) => {
    if (!window.confirm('Cancel this appointment? This will trigger waitlist auto-promotion if patients are waiting.')) return;
    try {
      await api.cancelAppointment(id);
      setMessage('Appointment CANCELLED. Slot released & waitlist checked.');
      loadAppointments();
      loadExistingSlots();
    } catch (err) {
      setError(err.message || 'Failed to cancel appointment.');
    }
  };

  if (activeTab === 'doctor-appointments') {
    return (
      <div className="container">
        <h2 style={{ marginBottom: '1.5rem', fontWeight: 800 }}>📋 Doctor Appointments Log</h2>
        {message && <div className="alert alert-success">{message}</div>}
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="card">
          {appointments.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No appointments scheduled yet.</p>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Patient Name</th>
                    <th>Phone</th>
                    <th>Date</th>
                    <th>Time Slot</th>
                    <th>Notes</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {appointments.map((app) => (
                    <tr key={app.id}>
                      <td style={{ fontWeight: 700 }}>{app.patient.name}</td>
                      <td>{app.patient.phone}</td>
                      <td>{app.slot.date}</td>
                      <td>{app.slot.startTime} - {app.slot.endTime}</td>
                      <td style={{ fontStyle: 'italic', color: 'var(--text-muted)' }}>{app.notes}</td>
                      <td><span className={`badge badge-${app.status}`}>{app.status}</span></td>
                      <td>
                        {app.status === 'BOOKED' && (
                          <div style={{ display: 'flex', gap: '0.4rem' }}>
                            <button
                              className="btn btn-success btn-sm"
                              onClick={() => handleMarkComplete(app.id)}
                            >
                              Complete
                            </button>
                            <button
                              className="btn btn-danger btn-sm"
                              onClick={() => handleCancelAppointment(app.id)}
                            >
                              Cancel
                            </button>
                          </div>
                        )}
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
        <h2 style={{ fontWeight: 800, fontSize: '1.75rem' }}>🕒 Manage Doctor Availability Schedule</h2>
        <p style={{ color: 'var(--text-muted)' }}>Configure consultation slots for your clinic</p>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="grid-2">
        {/* Bulk Slot Generator Form */}
        <div className="card">
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>
            ⚡ Quick Bulk Slot Generator
          </h3>
          <form onSubmit={handleCreateBulkSlots}>
            <div className="form-group">
              <label className="form-label">Schedule Date</label>
              <input
                type="date"
                className="form-control"
                value={date}
                onChange={(e) => setDate(e.target.value)}
                required
              />
            </div>

            <div className="grid-2">
              <div className="form-group">
                <label className="form-label">Start Time</label>
                <input
                  type="time"
                  className="form-control"
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">End Time</label>
                <input
                  type="time"
                  className="form-control"
                  value={endTime}
                  onChange={(e) => setEndTime(e.target.value)}
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Slot Duration (Minutes)</label>
              <select
                className="form-control"
                value={duration}
                onChange={(e) => setDuration(e.target.value)}
              >
                <option value="15">15 Minutes</option>
                <option value="30">30 Minutes</option>
                <option value="45">45 Minutes</option>
                <option value="60">60 Minutes</option>
              </select>
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
              {loading ? 'Generating...' : '➕ Generate Slots'}
            </button>
          </form>
        </div>

        {/* Existing Slots Preview */}
        <div className="card">
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>
            Slots for {date}
          </h3>
          <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
            {existingSlots.length} Total Slots Created
          </p>

          {existingSlots.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No slots created for this date yet. Use the form to generate.</p>
          ) : (
            <div className="slot-grid">
              {existingSlots.map((s) => (
                <div key={s.id} className={`slot-pill ${s.status}`}>
                  <span>{s.startTime} - {s.endTime}</span>
                  <span style={{ fontSize: '0.75rem' }}>{s.status}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
