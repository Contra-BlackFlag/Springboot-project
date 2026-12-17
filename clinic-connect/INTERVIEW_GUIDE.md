# ClinicConnect — TCS & Tech Interview Preparation Guide

This guide gives you exact, high-scoring answers to potential technical and architectural interview questions when presenting **ClinicConnect**.

---

## 1. How to Answer: "Why build this when Practo already exists?"

> **Interview Tip**: Never try to argue that a college project is superior to a multi-billion dollar platform. Instead, frame your application around **niche business requirements, clinic autonomy, and technical problem solving**.

### 🗣️ Perfect Interview Script:
> *"Large platforms like Practo focus on central doctor discovery and aggregator booking. **ClinicConnect** was designed to solve a different problem: providing a lightweight, autonomous appointment-management system that independent clinics can self-register and manage.*
> 
> *Our platform focuses heavily on **real-time slot availability, concurrency control (preventing double-bookings), and an automated waitlist system** for patient cancellations. Rather than competing as a global marketplace, ClinicConnect acts as a multi-tenant platform for clinics to control their own schedules and staff."*

---

## 2. Technical Deep-Dive: Concurrency & Double Booking Prevention

### The Interview Question:
> *"What happens if two patients attempt to book Dr. Sharma's 10:30 AM slot at the exact same millisecond?"*

### 🛠️ How ClinicConnect Handles It:
We implement **Database Pessimistic Write Locking** (`SELECT ... FOR UPDATE`) combined with `@Transactional` management in Spring Boot:

```java
// SlotRepository.java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT s FROM Slot s WHERE s.id = :id")
Optional<Slot> findByIdWithPessimisticLock(@Param("id") Long id);
```

### Execution Flow during simultaneous requests:
1. **Transaction A (Patient A)** and **Transaction B (Patient B)** arrive simultaneously at `AppointmentService.bookAppointment(slotId)`.
2. **Patient A** invokes `findByIdWithPessimisticLock(slotId)`. The database places an exclusive row-level lock (`PESSIMISTIC_WRITE`) on the `slots` row.
3. **Patient B's** thread is automatically suspended by the RDBMS until Transaction A releases the lock.
4. **Patient A** verifies `slot.getStatus() == SlotStatus.AVAILABLE`, updates status to `BOOKED`, creates the appointment, and commits the transaction.
5. **Patient B's** lock is released. Patient B re-reads the updated slot row, sees `status == BOOKED`, and Spring Boot throws a `SlotAlreadyBookedException`.
6. The REST Controller captures `SlotAlreadyBookedException` via `@RestControllerAdvice` and returns a clean `HTTP 409 Conflict` response to Patient B:
   ```json
   {
     "status": 409,
     "error": "Conflict - Double Booking Prevented",
     "message": "Slot starting at 10:30:00 is no longer available! Double booking prevented."
   }
   ```

---

## 3. Feature Highlight: Automated Cancellation Waitlist Engine

### How it works:
1. When all doctor slots for a date are full (`BOOKED`), patients can click **"Join Waitlist"**.
2. A record is added to the `waitlist_entries` table with status `WAITING`.
3. When **Patient A** or the **Doctor** cancels an appointment, `AppointmentService.cancelAppointment()` executes:
   - Updates appointment status to `CANCELLED`.
   - Resets slot status back to `AVAILABLE`.
   - Triggers `WaitlistService.processWaitlistNextInLine(doctor, date, slot)`.
4. The system queries:
   ```sql
   SELECT * FROM waitlist_entries 
   WHERE doctor_id = :doctorId AND waitlist_date = :date AND status = 'WAITING' 
   ORDER BY created_at ASC LIMIT 1;
   ```
5. The top patient is updated to `NOTIFIED` status, reserving the slot for them.

---

## 4. Entity-Relationship & Database Schema

### Table Definitions:
- `users`: Stores user identity, authentication credentials, and system role (`PATIENT`, `DOCTOR`, `ADMIN`).
- `clinics`: Stores clinic name, address, city, and contact details.
- `doctors`: Linked 1-to-1 with `users` and N-to-1 with `clinics`. Contains specialization and consultation fee.
- `slots`: Linked N-to-1 with `doctors`. Contains date, start_time, end_time, status, and `@Version` column.
- `appointments`: Linked to `patient`, `doctor`, and `slot` (`UNIQUE` constraint on `slot_id`).
- `waitlist_entries`: Linked to `patient`, `doctor`, and optional `desired_slot_id`.

---

## 5. System Architecture Summary

```
 React (Vite UI)
     │ (JSON / HTTP REST APIs)
     ▼
 Spring Controllers  (/api/auth, /api/doctors, /api/appointments, /api/waitlist)
     │
 Spring Services     (AuthService, AppointmentService with @Transactional & Waitlist engine)
     │
 Spring Repositories (JpaRepository with @Lock PESSIMISTIC_WRITE)
     │
 Database            (MySQL 8.0 / H2 in-memory compatibility)
```
