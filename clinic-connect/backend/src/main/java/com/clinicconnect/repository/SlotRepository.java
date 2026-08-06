package com.clinicconnect.repository;

import com.clinicconnect.entity.Slot;
import com.clinicconnect.entity.SlotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByDoctorIdAndDateOrderByStartTimeAsc(Long doctorId, LocalDate date);

    List<Slot> findByDoctorIdAndDateAndStatusOrderByStartTimeAsc(Long doctorId, LocalDate date, SlotStatus status);

    /**
     * Pessimistic locking mechanism to ensure atomic slot booking.
     * When Patient A attempts to book a slot, this query locks the row in MySQL / H2
     * using 'SELECT ... FOR UPDATE'. If Patient B simultaneously tries to book the same slot,
     * Patient B's transaction is held until Patient A's transaction commits or rolls back,
     * preventing double-booking race conditions.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdWithPessimisticLock(@Param("id") Long id);

    boolean existsByDoctorIdAndDateAndStartTime(Long doctorId, LocalDate date, java.time.LocalTime startTime);
}
