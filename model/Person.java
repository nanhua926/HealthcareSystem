package com.hms.model;

public abstract class Person {
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phoneNumber; // mapped to contactInfo

    public Person(String firstName, String lastName, String email, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Utility to get full name
    public String getName() {
        return firstName + " " + lastName;
    }

    // Getters and Setters
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getContactInfo() { return phoneNumber; } 
    
    public void setContactInfo(String contactInfo) { this.phoneNumber = contactInfo; }
    public void setEmail(String email) { this.email = email; }
}