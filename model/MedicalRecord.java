package com.hms.model;

import java.util.ArrayList;
import java.util.List;

public class MedicalRecord {
    private Long recordId;
    private Long patientId; 
    
    // aggregated history lists
    private List<Vitals> vitalsLog;
    private List<Appointment> appointmentHistory;
    private List<Prescription> prescriptionHistory;
    private List<Referral> referralHistory;
    private List<String> symptoms; 
    private List<String> allergies;
    
    public MedicalRecord(Long recordId, Long patientId) {
        this.recordId = recordId;
        this.patientId = patientId;
        
        // init empty lists to avoid null pointers
        this.vitalsLog = new ArrayList<>();
        this.appointmentHistory = new ArrayList<>();
        this.prescriptionHistory = new ArrayList<>();
        this.referralHistory = new ArrayList<>();
        this.symptoms = new ArrayList<>();
        this.allergies = new ArrayList<>();
    }

    // Getters
    public Long getRecordId() { return recordId; }
    public Long getPatientId() { return patientId; }
    
    public List<Vitals> getVitalsLog() { return vitalsLog; }
    public List<Appointment> getAppointmentHistory() { return appointmentHistory; }
    public List<Prescription> getPrescriptionHistory() { return prescriptionHistory; }
    public List<Referral> getReferralHistory() { return referralHistory; }
    public List<String> getSymptoms() { return symptoms; }

    // Helper methods for appending data
    public void addVitals(Vitals v) { this.vitalsLog.add(v); }
    public void addAppointment(Appointment a) { this.appointmentHistory.add(a); }
    public void addPrescription(Prescription p) { this.prescriptionHistory.add(p); }
    public void addReferral(Referral r) { this.referralHistory.add(r); }
    public void addSymptom(String s) { this.symptoms.add(s); }
    
    // summary for export
    public String toCSVString() {
        return recordId + "," + patientId + "," + 
               appointmentHistory.size() + " appointments," + 
               prescriptionHistory.size() + " prescriptions";
    }
}