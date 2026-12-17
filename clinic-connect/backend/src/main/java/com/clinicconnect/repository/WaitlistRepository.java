package com.clinicconnect.repository;

import com.clinicconnect.entity.WaitlistEntry;
import com.clinicconnect.entity.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    List<WaitlistEntry> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<WaitlistEntry> findByDoctorIdAndDateAndStatusOrderByCreatedAtAsc(Long doctorId, LocalDate date, WaitlistStatus status);
    Optional<WaitlistEntry> findFirstByDoctorIdAndDateAndStatusOrderByCreatedAtAsc(Long doctorId, LocalDate date, WaitlistStatus status);
    boolean existsByPatientIdAndDoctorIdAndDateAndStatus(Long patientId, Long doctorId, LocalDate date, WaitlistStatus status);
}
