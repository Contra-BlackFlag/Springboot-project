package com.clinicconnect.service;

import com.clinicconnect.dto.SlotCreateRequest;
import com.clinicconnect.entity.*;
import com.clinicconnect.exception.ResourceNotFoundException;
import com.clinicconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private ClinicRepository clinicRepository;

    public List<Doctor> getAllApprovedDoctors() {
        return doctorRepository.findByApprovedTrue();
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            return getAllApprovedDoctors();
        }
        return doctorRepository.findBySpecializationContainingIgnoreCaseAndApprovedTrue(specialization);
    }

    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
    }

    public List<Slot> getDoctorSlotsForDate(Long doctorId, LocalDate date) {
        return slotRepository.findByDoctorIdAndDateOrderByStartTimeAsc(doctorId, date);
    }

    @Transactional
    public Slot createSingleSlot(SlotCreateRequest request) {
        Doctor doctor = getDoctorById(request.getDoctorId());

        boolean exists = slotRepository.existsByDoctorIdAndDateAndStartTime(
            doctor.getId(), request.getDate(), request.getStartTime()
        );

        if (exists) {
            throw new IllegalArgumentException("Slot at " + request.getStartTime() + " already exists for this date.");
        }

        Slot slot = new Slot(doctor, request.getDate(), request.getStartTime(), request.getEndTime());
        return slotRepository.save(slot);
    }

    /**
     * Batch creation of daily schedule (e.g., 10:00 to 13:00 in 30-minute intervals)
     */
    @Transactional
    public List<Slot> createBulkSchedule(Long doctorId, LocalDate date, LocalTime startTime, LocalTime endTime, int durationMinutes) {
        Doctor doctor = getDoctorById(doctorId);
        List<Slot> createdSlots = new ArrayList<>();

        LocalTime current = startTime;
        while (current.plusMinutes(durationMinutes).isBefore(endTime) || current.plusMinutes(durationMinutes).equals(endTime)) {
            LocalTime next = current.plusMinutes(durationMinutes);
            boolean exists = slotRepository.existsByDoctorIdAndDateAndStartTime(doctor.getId(), date, current);
            if (!exists) {
                Slot slot = new Slot(doctor, date, current, next);
                createdSlots.add(slotRepository.save(slot));
            }
            current = next;
        }
        return createdSlots;
    }
}
