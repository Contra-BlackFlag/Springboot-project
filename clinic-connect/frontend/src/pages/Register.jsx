import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../services/api';

export const Register = ({ onSwitchToLogin }) => {
  const { register } = useAuth();
  const [role, setRole] = useState('PATIENT');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [phone, setPhone] = useState('');

  // Doctor specific
  const [clinics, setClinics] = useState([]);
  const [selectedClinicId, setSelectedClinicId] = useState('');
  const [newClinicName, setNewClinicName] = useState('');
  const [newClinicAddress, setNewClinicAddress] = useState('');
  const [newClinicCity, setNewClinicCity] = useState('');
  const [specialization, setSpecialization] = useState('General Physician');
  const [consultationFee, setConsultationFee] = useState('500');
  const [bio, setBio] = useState('');

  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (role === 'DOCTOR') {
      api.getClinics()
        .then(setClinics)
        .catch(console.error);
    }
  }, [role]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const payload = {
      name,
      email,
      password,
      phone,
      role,
    };

    if (role === 'DOCTOR') {
      payload.specialization = specialization;
      payload.consultationFee = parseFloat(consultationFee);
      payload.bio = bio;
      if (selectedClinicId) {
        payload.clinicId = parseInt(selectedClinicId);
      } else {
        payload.clinicName = newClinicName;
        payload.clinicAddress = newClinicAddress;
        payload.clinicCity = newClinicCity;
      }
    }

    try {
      await register(payload);
    } catch (err) {
      setError(err.message || 'Registration failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: '560px', margin: '3rem auto' }}>
      <div className="card">
        <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
          <h2 style={{ fontSize: '1.6rem', fontWeight: 800 }}>Create an Account</h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            Register as a Patient or Doctor/Clinic
          </p>
        </div>

        {error && <div className="alert alert-danger">{error}</div>}

        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
          <button
            type="button"
            className={`btn ${role === 'PATIENT' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ flex: 1 }}
            onClick={() => setRole('PATIENT')}
          >
            🧑‍💼 Patient
          </button>
          <button
            type="button"
            className={`btn ${role === 'DOCTOR' ? 'btn-primary' : 'btn-secondary'}`}
            style={{ flex: 1 }}
            onClick={() => setRole('DOCTOR')}
          >
            🩺 Doctor / Clinic
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Full Name</label>
              <input
                type="text"
                className="form-control"
                placeholder="John Doe"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input
                type="tel"
                className="form-control"
                placeholder="9876543210"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input
              type="email"
              className="form-control"
              placeholder="john@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-control"
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          {role === 'DOCTOR' && (
            <>
              <hr style={{ margin: '1.5rem 0', borderColor: 'var(--border-color)' }} />
              <h4 style={{ fontSize: '1rem', fontWeight: 700, marginBottom: '1rem' }}>Doctor & Clinic Information</h4>

              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Specialization</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="e.g. Cardiology, Pediatrics"
                    value={specialization}
                    onChange={(e) => setSpecialization(e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Consultation Fee (₹)</label>
                  <input
                    type="number"
                    className="form-control"
                    placeholder="500"
                    value={consultationFee}
                    onChange={(e) => setConsultationFee(e.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Select Existing Clinic OR Add New Clinic</label>
                <select
                  className="form-control"
                  value={selectedClinicId}
                  onChange={(e) => setSelectedClinicId(e.target.value)}
                >
                  <option value="">-- Create New Clinic Below --</option>
                  {clinics.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.city})
                    </option>
                  ))}
                </select>
              </div>

              {!selectedClinicId && (
                <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-md)', marginBottom: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Clinic Name</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="e.g. HealthCare Clinic"
                      value={newClinicName}
                      onChange={(e) => setNewClinicName(e.target.value)}
                      required={!selectedClinicId}
                    />
                  </div>
                  <div className="grid-2">
                    <div className="form-group">
                      <label className="form-label">Clinic Address</label>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="Street address"
                        value={newClinicAddress}
                        onChange={(e) => setNewClinicAddress(e.target.value)}
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label">City</label>
                      <input
                        type="text"
                        className="form-control"
                        placeholder="City"
                        value={newClinicCity}
                        onChange={(e) => setNewClinicCity(e.target.value)}
                      />
                    </div>
                  </div>
                </div>
              )}

              <div className="form-group">
                <label className="form-label">Bio / Profile Summary</label>
                <textarea
                  className="form-control"
                  rows="2"
                  placeholder="Brief description of experience..."
                  value={bio}
                  onChange={(e) => setBio(e.target.value)}
                ></textarea>
              </div>
            </>
          )}

          <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={loading}>
            {loading ? 'Creating Account...' : 'Complete Registration'}
          </button>
        </form>

        <p style={{ textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-muted)', marginTop: '1.25rem' }}>
          Already have an account?{' '}
          <button
            onClick={onSwitchToLogin}
            style={{ background: 'none', border: 'none', color: 'var(--primary)', fontWeight: 700, cursor: 'pointer' }}
          >
            Sign In Here
          </button>
        </p>
      </div>
    </div>
  );
};
