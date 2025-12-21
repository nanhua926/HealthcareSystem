package com.hms.model;

import java.time.LocalDate;

public class Staff extends Person {
    private Long staffId;
    private Long facilityId;

    private String role;
    private String department;
    private String employmentStatus;
    private LocalDate startDate;
    private String lineManager;
    private String accessLevel; 

    public Staff(Long id, String fName, String lName, String role, String dept, 
                 Long facId, String phone, String email, String empStatus, 
                 LocalDate start, String manager, String access) {
        super(fName, lName, email, phone);
        this.staffId = id;
        this.role = role;
        this.department = dept;
        this.facilityId = facId;
        this.employmentStatus = empStatus;
        this.startDate = start;
        this.lineManager = manager;
        this.accessLevel = access;
    }

    // Getters
    public Long getStaffId() { return staffId; }
    public Long getFacilityId() { return facilityId; }
    
    public String getRole() { return role; }
    public String getDepartment() { return department; }
    public String getEmploymentStatus() { return employmentStatus; }
    public LocalDate getStartDate() { return startDate; }
    public String getLineManager() { return lineManager; }
    public String getAccessLevel() { return accessLevel; }
    
    @Override
    public String toString() {
        return role + ": " + getName() + " (ID: " + staffId + ")";
    }

    public String toCSVString() {
        // format: id,first,last,role,dept,facId,phone,email,status,start,manager,access
        return String.join(",",
            String.valueOf(staffId), 
            getFirstName(), 
            getLastName(), 
            role, 
            department, 
            String.valueOf(facilityId), 
            getContactInfo(), 
            getEmail(), 
            employmentStatus,
            startDate != null ? startDate.toString() : "", 
            lineManager != null ? lineManager : "", 
            accessLevel
        );
    }
}