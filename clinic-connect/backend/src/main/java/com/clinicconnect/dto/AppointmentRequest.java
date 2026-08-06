package com.clinicconnect.dto;

import jakarta.validation.constraints.NotNull;

public class AppointmentRequest {
    @NotNull
    private Long patientId;
    @NotNull
    private Long slotId;
    private String notes;

    public AppointmentRequest() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
