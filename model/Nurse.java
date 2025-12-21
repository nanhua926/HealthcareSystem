package com.hms.model;

import java.time.LocalDate;

public class Nurse extends Person {
    private Long nurseId;
    private String wardAssignment; // assigned unit/ward
    private String shift;          // current rotation (e.g., Day, Night)

    public Nurse(Long nurseId, String firstName, String lastName, String contactInfo, 
                 String email, String wardAssignment, String shift) {
        super(firstName, lastName, email, contactInfo);
        this.nurseId = nurseId;
        this.wardAssignment = wardAssignment;
        this.shift = shift;
    }

    public Long getNurseId() { return nurseId; }
    public String getWardAssignment() { return wardAssignment; }
    public String getShift() { return shift; }

    // operational methods
    public void updateVitals(Long patientId, Vitals vitals) {
        // placeholder for vitals logging logic
        System.out.println("Updating vitals for patient: " + patientId);
    }

    public void provideBasicCare(Long patientId) {
        System.out.println("Providing care to patient: " + patientId);
    }

    @Override
    public String toString() {
        return "Nurse " + getName() + " (Ward: " + wardAssignment + ")";
    }

    public String toCSVString() {
        return String.join(",",
            String.valueOf(nurseId),
            getFirstName(),
            getLastName(),
            getContactInfo(),
            getEmail(),
            wardAssignment,
            shift
        );
    }
}