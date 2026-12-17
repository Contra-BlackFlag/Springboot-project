package com.clinicconnect.service;

import com.clinicconnect.dto.WaitlistRequest;
import com.clinicconnect.entity.*;
import com.clinicconnect.exception.ResourceNotFoundException;
import com.clinicconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class WaitlistService {

    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Transactional
    public WaitlistEntry joinWaitlist(WaitlistRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        Slot desiredSlot = null;
        if (request.getDesiredSlotId() != null) {
            desiredSlot = slotRepository.findById(request.getDesiredSlotId()).orElse(null);
        }

        boolean alreadyWaiting = waitlistRepository.existsByPatientIdAndDoctorIdAndDateAndStatus(
            patient.getId(), doctor.getId(), request.getDate(), WaitlistStatus.WAITING
        );

        if (alreadyWaiting) {
            throw new IllegalArgumentException("Patient is already on the waitlist for this doctor and date.");
        }

        WaitlistEntry entry = new WaitlistEntry(patient, doctor, request.getDate(), desiredSlot);
        return waitlistRepository.save(entry);
    }

    public List<WaitlistEntry> getPatientWaitlist(Long patientId) {
        return waitlistRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    /**
     * Called automatically when an appointment is cancelled.
     * Finds the next patient waiting on the list for this doctor/date and notifies/promotes them.
     */
    @Transactional
    public Optional<WaitlistEntry> processWaitlistNextInLine(Doctor doctor, LocalDate date, Slot availableSlot) {
        Optional<WaitlistEntry> nextPatientOpt = waitlistRepository
                .findFirstByDoctorIdAndDateAndStatusOrderByCreatedAtAsc(doctor.getId(), date, WaitlistStatus.WAITING);

        if (nextPatientOpt.isPresent()) {
            WaitlistEntry entry = nextPatientOpt.get();
            entry.setStatus(WaitlistStatus.NOTIFIED);
            entry.setDesiredSlot(availableSlot);
            waitlistRepository.save(entry);
            return Optional.of(entry);
        }
        return Optional.empty();
    }
}
