package com.clinicconnect.controller;

import com.clinicconnect.dto.SlotCreateRequest;
import com.clinicconnect.entity.Slot;
import com.clinicconnect.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class SlotController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Slot>> getSlotsForDoctor(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(doctorService.getDoctorSlotsForDate(doctorId, date));
    }

    @PostMapping
    public ResponseEntity<Slot> createSlot(@Valid @RequestBody SlotCreateRequest request) {
        return ResponseEntity.ok(doctorService.createSingleSlot(request));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<Slot>> createBulkSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
            @RequestParam(defaultValue = "30") int durationMinutes) {
        return ResponseEntity.ok(doctorService.createBulkSchedule(doctorId, date, startTime, endTime, durationMinutes));
    }
}
