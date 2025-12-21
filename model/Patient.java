package com.hms.model;

import java.time.LocalDate;

public class Patient extends Person {
    private Long patientId;
    
    private LocalDate dateOfBirth;
    private String address;
    
    private String insuranceInfo;
    private String medicalHistory;

    // additional business fields
    private String nhsNumber;
    private String gender;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private LocalDate registrationDate; 
    private Long gpSurgeryId; 

    public Patient(Long patientId, String firstName, String lastName, LocalDate dob, 
                   String contactInfo, String address, String insuranceInfo, String medicalHistory) {
        super(firstName, lastName, null, contactInfo); // email set to null or handled via setters
        this.patientId = patientId;
        this.dateOfBirth = dob;
        this.address = address;
        this.insuranceInfo = insuranceInfo;
        this.medicalHistory = medicalHistory;
    }

    // Full constructor including optional fields
    public Patient(Long patientId, String firstName, String lastName, LocalDate dob, 
                   String nhsNumber, String gender, String phone, String email, 
                   String address, String insuranceInfo, String medicalHistory,
                   String emergName, String emergPhone, LocalDate regDate) {
        super(firstName, lastName, email, phone);
        this.patientId = patientId;
        this.dateOfBirth = dob;
        this.nhsNumber = nhsNumber;
        this.gender = gender;
        this.address = address;
        this.insuranceInfo = insuranceInfo;
        this.medicalHistory = medicalHistory;
        this.emergencyContactName = emergName;
        this.emergencyContactPhone = emergPhone;
        this.registrationDate = regDate;
    }
    
    public String getGender() { return gender; }
    public Long getPatientId() { return patientId; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getInsuranceInfo() { return insuranceInfo; }
    public String getMedicalHistory() { return medicalHistory; }

    
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    @Override
    public String toString() {
        return getName() + " (ID: " + patientId + ")";
    }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(patientId),
            getFirstName(),
            getLastName(),
            dateOfBirth != null ? dateOfBirth.toString() : "",
            nhsNumber != null ? nhsNumber : "",
            gender != null ? gender : "",
            getContactInfo() != null ? getContactInfo() : "",
            getEmail() != null ? getEmail() : "",
            address != null ? address : "",
            insuranceInfo != null ? insuranceInfo : "None",
            medicalHistory != null ? medicalHistory : "None",
            emergencyContactName != null ? emergencyContactName : "",
            emergencyContactPhone != null ? emergencyContactPhone : "",
            registrationDate != null ? registrationDate.toString() : LocalDate.now().toString()
        );
    }
}