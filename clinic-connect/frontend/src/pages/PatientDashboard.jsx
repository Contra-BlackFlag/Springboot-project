import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../services/api';

export const PatientDashboard = ({ activeTab }) => {
  const { user } = useAuth();
  const [doctors, setDoctors] = useState([]);
  const [specialization, setSpecialization] = useState('');
  const [selectedDoctor, setSelectedDoctor] = useState(null);
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
  const [slots, setSlots] = useState([]);
  
  const [myAppointments, setMyAppointments] = useState([]);
  const [myWaitlist, setMyWaitlist] = useState([]);

  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loadingSlots, setLoadingSlots] = useState(false);

  useEffect(() => {
    loadDoctors();
    loadAppointments();
    loadWaitlist();
  }, [user]);

  useEffect(() => {
    if (selectedDoctor) {
      loadSlots(selectedDoctor.id, selectedDate);
    }
  }, [selectedDoctor, selectedDate]);

  const loadDoctors = async () => {
    try {
      const data = await api.getDoctors(specialization);
      setDoctors(data);
      if (data.length > 0 && !selectedDoctor) {
        setSelectedDoctor(data[0]);
      }
    } catch (err) {
      console.error(err);
    }
  };

  const loadSlots = async (doctorId, date) => {
    setLoadingSlots(true);
    try {
      const data = await api.getDoctorSlots(doctorId, date);
      setSlots(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoadingSlots(false);
    }
  };

  const loadAppointments = async () => {
    try {
      const data = await api.getPatientAppointments(user.userId);
      setMyAppointments(data);
    } catch (err) {
      console.error(err);
    }
  };

  const loadWaitlist = async () => {
    try {
      const data = await api.getPatientWaitlist(user.userId);
      setMyWaitlist(data);
    } catch (err) {
      console.error(err);
    }
  };

  const handleBookSlot = async (slotId) => {
    setMessage('');
    setError('');
    try {
      await api.bookAppointment({
        patientId: user.userId,
        slotId: slotId,
        notes: 'Routine Consultation Request',
      });
      setMessage('✅ Appointment booked successfully!');
      loadSlots(selectedDoctor.id, selectedDate);
      loadAppointments();
    } catch (err) {
      setError(err.message || 'Double booking error or slot unavailable!');
    }
  };

  const handleJoinWaitlist = async () => {
    setMessage('');
    setError('');
    try {
      await api.joinWaitlist({
        patientId: user.userId,
        doctorId: selectedDoctor.id,
        date: selectedDate,
      });
      setMessage('⏳ Added to Doctor waitlist! You will be auto-promoted when a slot cancels.');
      loadWaitlist();
    } catch (err) {
      setError(err.message || 'Could not join waitlist.');
    }
  };

  const handleCancelAppointment = async (appointmentId) => {
    if (!window.confirm('Are you sure you want to cancel this appointment?')) return;
    try {
      await api.cancelAppointment(appointmentId);
      setMessage('Appointment cancelled. If patients were on the waitlist, they were notified!');
      loadAppointments();
      if (selectedDoctor) loadSlots(selectedDoctor.id, selectedDate);
    } catch (err) {
      setError(err.message || 'Failed to cancel appointment.');
    }
  };

  if (activeTab === 'appointments') {
    return (
      <div className="container">
        <h2 style={{ marginBottom: '1.5rem', fontWeight: 800 }}>📅 My Appointment History</h2>
        {message && <div className="alert alert-success">{message}</div>}
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="card">
          {myAppointments.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>No appointments booked yet.</p>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Doctor</th>
                    <th>Clinic</th>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {myAppointments.map((app) => (
                    <tr key={app.id}>
                      <td style={{ fontWeight: 700 }}>{app.doctor.user.name} ({app.doctor.specialization})</td>
                      <td>{app.doctor.clinic ? app.doctor.clinic.name : 'Independent Clinic'}</td>
                      <td>{app.slot.date}</td>
                      <td>{app.slot.startTime} - {app.slot.endTime}</td>
                      <td><span className={`badge badge-${app.status}`}>{app.status}</span></td>
                      <td>
                        {app.status === 'BOOKED' && (
                          <button
                            className="btn btn-danger btn-sm"
                            onClick={() => handleCancelAppointment(app.id)}
                          >
                            Cancel
                          </button>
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

  if (activeTab === 'waitlist') {
    return (
      <div className="container">
        <h2 style={{ marginBottom: '1.5rem', fontWeight: 800 }}>⏳ My Active Waitlist Requests</h2>
        <div className="card">
          {myWaitlist.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>You are not currently on any doctor waitlists.</p>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Doctor</th>
                    <th>Specialization</th>
                    <th>Desired Date</th>
                    <th>Status</th>
                    <th>Waitlist Joined On</th>
                  </tr>
                </thead>
                <tbody>
                  {myWaitlist.map((w) => (
                    <tr key={w.id}>
                      <td style={{ fontWeight: 700 }}>{w.doctor.user.name}</td>
                      <td>{w.doctor.specialization}</td>
                      <td>{w.date}</td>
                      <td><span className={`badge badge-${w.status}`}>{w.status}</span></td>
                      <td>{new Date(w.createdAt).toLocaleString()}</td>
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

  // Default: Doctor Search & Slot Booking Page
  const availableCount = slots.filter((s) => s.status === 'AVAILABLE').length;

  return (
    <div className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <div>
          <h2 style={{ fontWeight: 800, fontSize: '1.75rem' }}>Find & Book Doctor Appointments</h2>
          <p style={{ color: 'var(--text-muted)' }}>Select a doctor, view real-time slot availability, or join the waitlist</p>
        </div>
        <div style={{ display: 'flex', gap: '0.5rem' }}>
          <input
            type="text"
            className="form-control"
            placeholder="Search by Specialization..."
            value={specialization}
            onChange={(e) => setSpecialization(e.target.value)}
            style={{ width: '240px' }}
          />
          <button className="btn btn-primary" onClick={loadDoctors}>Search</button>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div style={{ display: 'grid', gridTemplateColumns: '320px 1fr', gap: '1.5rem' }}>
        {/* Doctor List */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Available Doctors</h3>
          {doctors.map((doc) => (
            <div
              key={doc.id}
              className="card"
              style={{
                cursor: 'pointer',
                borderColor: selectedDoctor?.id === doc.id ? 'var(--primary)' : 'var(--border-color)',
                background: selectedDoctor?.id === doc.id ? 'var(--primary-light)' : 'white',
                padding: '1.25rem',
              }}
              onClick={() => setSelectedDoctor(doc)}
            >
              <div style={{ fontWeight: 800, fontSize: '1.05rem', color: 'var(--text-dark)' }}>{doc.user.name}</div>
              <div style={{ color: 'var(--secondary)', fontWeight: 700, fontSize: '0.85rem' }}>{doc.specialization}</div>
              <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginTop: '0.35rem' }}>
                🏥 {doc.clinic ? doc.clinic.name : 'Independent Clinic'}
              </div>
              <div style={{ fontWeight: 700, color: 'var(--primary-hover)', marginTop: '0.5rem', fontSize: '0.9rem' }}>
                ₹{doc.consultationFee} Consultation Fee
              </div>
            </div>
          ))}
        </div>

        {/* Slot Selection & Booking Panel */}
        {selectedDoctor && (
          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingBottom: '1rem', borderBottom: '1px solid var(--border-color)' }}>
              <div>
                <h3 style={{ fontSize: '1.3rem', fontWeight: 800 }}>{selectedDoctor.user.name}</h3>
                <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)' }}>{selectedDoctor.bio}</p>
              </div>
              <div>
                <label className="form-label" style={{ fontSize: '0.8rem' }}>Select Date</label>
                <input
                  type="date"
                  className="form-control"
                  value={selectedDate}
                  onChange={(e) => setSelectedDate(e.target.value)}
                />
              </div>
            </div>

            <div style={{ marginTop: '1.5rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h4 style={{ fontSize: '1rem', fontWeight: 700 }}>
                  Available Slots for {selectedDate}
                </h4>
                <span className="badge badge-COMPLETED">
                  {availableCount} Available
                </span>
              </div>

              {loadingSlots ? (
                <p style={{ marginTop: '1rem', color: 'var(--text-muted)' }}>Loading real-time availability...</p>
              ) : slots.length === 0 ? (
                <div style={{ padding: '2rem 1rem', textAlign: 'center', background: '#f8fafc', borderRadius: 'var(--radius-md)', marginTop: '1rem' }}>
                  <p style={{ fontWeight: 700, marginBottom: '0.5rem' }}>No schedule slots created for this date by the doctor.</p>
                  <button className="btn btn-secondary btn-sm" onClick={handleJoinWaitlist}>
                    ⏳ Join Waitlist for {selectedDate}
                  </button>
                </div>
              ) : (
                <>
                  <div className="slot-grid">
                    {slots.map((slot) => (
                      <div
                        key={slot.id}
                        className={`slot-pill ${slot.status}`}
                        onClick={() => slot.status === 'AVAILABLE' && handleBookSlot(slot.id)}
                      >
                        <span>{slot.startTime} - {slot.endTime}</span>
                        <span style={{ fontSize: '0.75rem' }}>
                          {slot.status === 'AVAILABLE' ? '👉 BOOK' : '🔒 BOOKED'}
                        </span>
                      </div>
                    ))}
                  </div>

                  {availableCount === 0 && (
                    <div style={{ marginTop: '1.5rem', padding: '1rem', background: '#fffbeb', border: '1px solid #fef3c7', borderRadius: 'var(--radius-md)' }}>
                      <p style={{ fontSize: '0.9rem', color: '#b45309', fontWeight: 600, marginBottom: '0.5rem' }}>
                        All slots are currently booked for this doctor on {selectedDate}.
                      </p>
                      <button className="btn btn-primary btn-sm" onClick={handleJoinWaitlist}>
                        ⏳ Join Waitlist (Get notified on cancellation)
                      </button>
                    </div>
                  )}
                </>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
