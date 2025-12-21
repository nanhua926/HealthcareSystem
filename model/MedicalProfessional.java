package com.hms.model;

import java.time.LocalDate;

public class MedicalProfessional extends Person {
    private Long employeeId;
    
    private String licenseNumber;  
    private String specialization; 
    private String qualifications; 

    // employment details
    private String title;
    private Long workplaceId; 
    private String employmentStatus;
    private LocalDate startDate;

    public MedicalProfessional(Long employeeId, String fName, String lName, String title, 
                               String specialization, String licenseNumber, String qualifications,
                               String phone, String email, Long workplaceId) {
        super(fName, lName, email, phone);
        this.employeeId = employeeId;
        this.title = title;
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.qualifications = qualifications;
        this.workplaceId = workplaceId;
    }

    public Long getEmployeeId() { return employeeId; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getSpecialization() { return specialization; }
    public String getQualifications() { return qualifications; }

    @Override
    public String toString() {
        return title + " " + getName() + " [" + specialization + "]";
    }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(employeeId),
            getFirstName(),
            getLastName(),
            title != null ? title : "Dr",
            specialization != null ? specialization : "General",
            licenseNumber != null ? licenseNumber : "",
            qualifications != null ? qualifications : "",
            getContactInfo() != null ? getContactInfo() : "",
            getEmail() != null ? getEmail() : "",
            String.valueOf(workplaceId)
        );
    }
}