package com.hms.model;

import java.time.LocalDate;

public class Prescription {
    private Long prescriptionId;
    private Long patientId;
    private Long medicalProfessionalId; 

    private LocalDate prescriptionDate;
    private String medicationName;
    private String dosage;
    private String frequency;
    private String duration; // String type (e.g. "7 days")
    private int quantity;    
    private String instructions;
    private String pharmacyName;
    private String status;   
    private LocalDate issueDate;

    // Strict parameter order required for CSV parsing
    public Prescription(Long id, Long pid, Long mpId, LocalDate date,
                        String medName, String dosage, String freq, String duration, int qty,
                        String instruct, String pharmacy, String status, LocalDate issue) {
        this.prescriptionId = id;
        this.patientId = pid;
        this.medicalProfessionalId = mpId;
        this.prescriptionDate = date;
        this.medicationName = medName;
        this.dosage = dosage;
        this.frequency = freq;
        this.duration = duration;
        this.quantity = qty;
        this.instructions = instruct;
        this.pharmacyName = pharmacy;
        this.status = status;
        this.issueDate = issue;
    }

    // Getters
    public Long getPrescriptionId() { return prescriptionId; }
    public Long getPatientId() { return patientId; }
    public Long getMedicalProfessionalId() { return medicalProfessionalId; }
    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public String getMedicationName() { return medicationName; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public String getDuration() { return duration; }
    public int getQuantity() { return quantity; }
    public String getInstructions() { return instructions; }
    public String getPharmacyName() { return pharmacyName; }
    public String getStatus() { return status; }
    public LocalDate getIssueDate() { return issueDate; }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(prescriptionId),
            String.valueOf(patientId),
            String.valueOf(medicalProfessionalId),
            prescriptionDate != null ? prescriptionDate.toString() : LocalDate.now().toString(),
            medicationName,
            dosage,
            frequency,
            duration,
            String.valueOf(quantity),
            instructions,
            pharmacyName != null ? pharmacyName : "Hospital Pharmacy",
            status,
            issueDate != null ? issueDate.toString() : LocalDate.now().toString()
        );
    }
}