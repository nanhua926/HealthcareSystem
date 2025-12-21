package com.hms.model;

import java.time.LocalDate;

public class Referral {
    private Long referralId;
    private Long patientId;
    
    // Linking fields
    private Long referringGPId;     
    private Long specialistId;      
    
    private LocalDate referralDate;
    private String reason;          
    private String urgency;         
    private String status;          
    private String notes;

    // Extended attributes
    private String clinicalSummary; 
    private LocalDate createdDate;
    private LocalDate lastUpdated;

    public Referral(Long id, Long pid, Long gpId, Long specId, 
                    LocalDate date, String urgency, String reason, 
                    String status, String notes, String summary) {
        this.referralId = id;
        this.patientId = pid;
        this.referringGPId = gpId;
        this.specialistId = specId;
        this.referralDate = date;
        this.urgency = urgency;
        this.reason = reason;
        this.status = status;
        this.notes = notes;
        this.clinicalSummary = summary;
        this.createdDate = LocalDate.now();
        this.lastUpdated = LocalDate.now();
    }

    // Getters
    public Long getReferralId() { return referralId; }
    public Long getReferringGPId() { return referringGPId; }
    public Long getSpecialistId() { return specialistId; }
    public String getStatus() { return status; }
    
    // Status tracking methods
    public void send() { this.status = "SENT"; }
    public String trackStatus() { return this.status; }
    public void updateStatus(String newStatus) { 
        this.status = newStatus; 
        this.lastUpdated = LocalDate.now();
    }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(referralId),
            String.valueOf(patientId),
            String.valueOf(referringGPId),
            String.valueOf(specialistId),
            referralDate != null ? referralDate.toString() : "",
            urgency,
            reason,
            status,
            notes != null ? notes : "",
            clinicalSummary != null ? clinicalSummary : ""
        );
    }

    public Long getPatientId() { return patientId; }
    public String getUrgency() { 
        return urgency; 
    }
}