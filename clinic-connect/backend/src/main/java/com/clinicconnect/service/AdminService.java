package com.clinicconnect.service;

import com.clinicconnect.entity.*;
import com.clinicconnect.exception.ResourceNotFoundException;
import com.clinicconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ClinicRepository clinicRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<Doctor> getPendingDoctors() {
        return doctorRepository.findByApprovedFalse();
    }

    public Doctor approveDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        doctor.setApproved(true);
        return doctorRepository.save(doctor);
    }

    public Map<String, Object> getPlatformStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalDoctors", doctorRepository.count());
        stats.put("approvedDoctors", doctorRepository.findByApprovedTrue().size());
        stats.put("totalClinics", clinicRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("completedAppointments", appointmentRepository.countByStatus(AppointmentStatus.COMPLETED));
        stats.put("bookedAppointments", appointmentRepository.countByStatus(AppointmentStatus.BOOKED));
        return stats;
    }
}
