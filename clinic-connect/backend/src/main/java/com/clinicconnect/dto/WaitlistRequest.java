package com.clinicconnect.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class WaitlistRequest {
    @NotNull
    private Long patientId;
    @NotNull
    private Long doctorId;
    @NotNull
    private LocalDate date;
    private Long desiredSlotId;

    public WaitlistRequest() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public Long getDesiredSlotId() { return desiredSlotId; }
    public void setDesiredSlotId(Long desiredSlotId) { this.desiredSlotId = desiredSlotId; }
}
