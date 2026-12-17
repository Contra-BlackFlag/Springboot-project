package com.clinicconnect.service;

import com.clinicconnect.dto.AuthRequest;
import com.clinicconnect.dto.AuthResponse;
import com.clinicconnect.dto.RegisterRequest;
import com.clinicconnect.entity.*;
import com.clinicconnect.exception.ResourceNotFoundException;
import com.clinicconnect.repository.ClinicRepository;
import com.clinicconnect.repository.DoctorRepository;
import com.clinicconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ClinicRepository clinicRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered!");
        }

        User user = new User(
            request.getName(),
            request.getEmail(),
            request.getPassword(), // In production, use BCryptPasswordEncoder
            request.getPhone(),
            request.getRole()
        );
        userRepository.save(user);

        Long doctorId = null;
        if (request.getRole() == Role.DOCTOR) {
            Clinic clinic = null;
            if (request.getClinicId() != null) {
                clinic = clinicRepository.findById(request.getClinicId())
                        .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));
            } else if (request.getClinicName() != null && !request.getClinicName().isBlank()) {
                clinic = new Clinic(
                    request.getClinicName(),
                    request.getClinicAddress() != null ? request.getClinicAddress() : "Main Road",
                    request.getClinicCity() != null ? request.getClinicCity() : "Mumbai",
                    request.getPhone()
                );
                clinicRepository.save(clinic);
            }

            Doctor doctor = new Doctor(
                user,
                clinic,
                request.getSpecialization() != null ? request.getSpecialization() : "General Physician",
                request.getConsultationFee() != null ? request.getConsultationFee() : 500.0,
                request.getBio() != null ? request.getBio() : "Experienced practitioner."
            );
            doctorRepository.save(doctor);
            doctorId = doctor.getId();
        }

        String dummyJwtToken = "token_" + user.getId() + "_" + System.currentTimeMillis();
        return new AuthResponse(
            dummyJwtToken,
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            doctorId,
            "Registration successful!"
        );
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Long doctorId = null;
        if (user.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUserId(user.getId()).orElse(null);
            if (doctor != null) doctorId = doctor.getId();
        }

        String dummyJwtToken = "token_" + user.getId() + "_" + System.currentTimeMillis();
        return new AuthResponse(
            dummyJwtToken,
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            doctorId,
            "Login successful!"
        );
    }
}
