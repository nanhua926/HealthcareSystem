package com.hms.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private Long appointmentId;
    private Long patientId;
    private Long medicalProfessionalId; 
    
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private AppointmentStatus status; 
    private String type; 
    private String notes;

    // legacy fields
    private Long facilityId;
    private int durationMinutes;
    private String reasonForVisit;

    public Appointment(Long id, Long pid, Long mpId, LocalDate date, LocalTime time, 
                       String type, AppointmentStatus status, String notes) {
        this.appointmentId = id;
        this.patientId = pid;
        this.medicalProfessionalId = mpId;
        this.appointmentDate = date;
        this.appointmentTime = time;
        this.type = type;
        this.status = status;
        this.notes = notes;
    }

    public Long getAppointmentId() { return appointmentId; }
    public Long getMedicalProfessionalId() { return medicalProfessionalId; }
    
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public LocalTime getAppointmentTime() { return appointmentTime; }
    public AppointmentStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public String getType() { return type; }

    // state management methods
    public void cancel() {
        this.status = AppointmentStatus.CANCELLED;
    }
    
    public void confirm() {
        this.status = AppointmentStatus.CONFIRMED;
    }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(appointmentId), 
            String.valueOf(patientId), 
            String.valueOf(medicalProfessionalId),
            appointmentDate.toString(), 
            appointmentTime.toString(),
            status.toString(),
            type,
            notes != null ? notes : ""
        );
    }

    public Long getPatientId() { return patientId; }
}