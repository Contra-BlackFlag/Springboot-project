package com.clinicconnect.service;

import com.clinicconnect.dto.AppointmentRequest;
import com.clinicconnect.entity.*;
import com.clinicconnect.exception.ResourceNotFoundException;
import com.clinicconnect.exception.SlotAlreadyBookedException;
import com.clinicconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private WaitlistService waitlistService;

    /**
     * ATOMIC BOOKING TRANSACTION WITH CONCURRENCY CONTROL
     * 
     * Uses Pessimistic Write Lock (`findByIdWithPessimisticLock`) to lock the target slot row
     * at the Database level (SELECT ... FOR UPDATE).
     * If two patients (Patient A and Patient B) attempt to book the exact same 10:30 slot simultaneously:
     * 1. Patient A acquires the DB row lock first.
     * 2. Patient B's request blocks waiting for the transaction.
     * 3. Patient A checks status (AVAILABLE), changes status to BOOKED, and commits.
     * 4. Patient B acquires lock, inspects status (now BOOKED), and receives SlotAlreadyBookedException (HTTP 409).
     */
    @Transactional
    public Appointment bookAppointment(AppointmentRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + request.getPatientId()));

        // Pessimistic DB Lock on the Slot row
        Slot slot = slotRepository.findByIdWithPessimisticLock(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with ID: " + request.getSlotId()));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotAlreadyBookedException("Slot starting at " + slot.getStartTime() + " is no longer available! Double booking prevented.");
        }

        // Mark slot booked
        slot.setStatus(SlotStatus.BOOKED);
        slotRepository.save(slot);

        // Create appointment record
        Appointment appointment = new Appointment(
            patient,
            slot.getDoctor(),
            slot,
            request.getNotes() != null ? request.getNotes() : "Routine Consultation"
        );

        return appointmentRepository.save(appointment);
    }

    /**
     * APPOINTMENT CANCELLATION & AUTOMATIC WAITLIST PROMOTION
     * 
     * When an appointment is cancelled:
     * 1. Appointment status is set to CANCELLED.
     * 2. Slot status is reset to AVAILABLE.
     * 3. System checks the Waitlist for this Doctor & Date. If a patient is waiting,
     *    they are notified/promoted to book the newly freed slot!
     */
    @Transactional
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Appointment is already cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Slot slot = appointment.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);
        slotRepository.save(slot);

        // Trigger Waitlist promotion logic
        waitlistService.processWaitlistNextInLine(slot.getDoctor(), slot.getDate(), slot);

        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment completeAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    public List<Appointment> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId);
    }
}
