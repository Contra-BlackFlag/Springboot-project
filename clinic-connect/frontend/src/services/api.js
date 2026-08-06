const API_BASE_URL = 'http://localhost:8080/api';

async function request(endpoint, options = {}) {
  const defaultHeaders = {
    'Content-Type': 'application/json',
  };

  const config = {
    ...options,
    headers: {
      ...defaultHeaders,
      ...options.headers,
    },
  };

  if (options.body && typeof options.body === 'object') {
    config.body = JSON.stringify(options.body);
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, config);
  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(data.message || data.error || 'An error occurred with the API request.');
  }

  return data;
}

export const api = {
  // Auth
  login: (credentials) => request('/auth/login', { method: 'POST', body: credentials }),
  register: (userData) => request('/auth/register', { method: 'POST', body: userData }),

  // Doctors & Clinics
  getDoctors: (specialization) => request(`/doctors${specialization ? `?specialization=${encodeURIComponent(specialization)}` : ''}`),
  getDoctorById: (id) => request(`/doctors/${id}`),
  getClinics: () => request('/clinics'),

  // Slots
  getDoctorSlots: (doctorId, date) => request(`/slots/doctor/${doctorId}?date=${date}`),
  createSlot: (slotData) => request('/slots', { method: 'POST', body: slotData }),
  createBulkSlots: (doctorId, date, startTime, endTime, durationMinutes = 30) =>
    request(`/slots/bulk?doctorId=${doctorId}&date=${date}&startTime=${startTime}&endTime=${endTime}&durationMinutes=${durationMinutes}`, { method: 'POST' }),

  // Appointments
  bookAppointment: (bookingData) => request('/appointments/book', { method: 'POST', body: bookingData }),
  cancelAppointment: (id) => request(`/appointments/${id}/cancel`, { method: 'PUT' }),
  completeAppointment: (id) => request(`/appointments/${id}/complete`, { method: 'PUT' }),
  getPatientAppointments: (patientId) => request(`/appointments/patient/${patientId}`),
  getDoctorAppointments: (doctorId) => request(`/appointments/doctor/${doctorId}`),

  // Waitlist
  joinWaitlist: (waitlistData) => request('/waitlist/join', { method: 'POST', body: waitlistData }),
  getPatientWaitlist: (patientId) => request(`/waitlist/patient/${patientId}`),

  // Admin
  getPendingDoctors: () => request('/admin/pending-doctors'),
  approveDoctor: (doctorId) => request(`/admin/approve-doctor/${doctorId}`, { method: 'PUT' }),
  getAdminStats: () => request('/admin/stats'),
};
