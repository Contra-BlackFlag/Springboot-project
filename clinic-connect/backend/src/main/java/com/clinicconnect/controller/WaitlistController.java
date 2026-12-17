package com.clinicconnect.controller;

import com.clinicconnect.dto.WaitlistRequest;
import com.clinicconnect.entity.WaitlistEntry;
import com.clinicconnect.service.WaitlistService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waitlist")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class WaitlistController {

    @Autowired
    private WaitlistService waitlistService;

    @PostMapping("/join")
    public ResponseEntity<WaitlistEntry> joinWaitlist(@Valid @RequestBody WaitlistRequest request) {
        return ResponseEntity.ok(waitlistService.joinWaitlist(request));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<WaitlistEntry>> getPatientWaitlist(@PathVariable Long patientId) {
        return ResponseEntity.ok(waitlistService.getPatientWaitlist(patientId));
    }
}
