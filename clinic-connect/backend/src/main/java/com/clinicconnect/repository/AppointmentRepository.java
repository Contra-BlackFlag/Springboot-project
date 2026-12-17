package com.clinicconnect.repository;

import com.clinicconnect.entity.Appointment;
import com.clinicconnect.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    Optional<Appointment> findBySlotId(Long slotId);
    long countByStatus(AppointmentStatus status);
}
