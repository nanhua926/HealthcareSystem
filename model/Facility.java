package com.hms.model;

import java.util.List;
import java.util.Map;

public class Facility {
    private Long facilityId; 
    private String name;
    private String address;
    private String type;
    
    private List<String> departments; 

    // additional details
    private String phoneNumber;
    private Map<String, Boolean> availability; 

    public Facility(Long id, String name, String address, String type, List<String> departments) {
        this.facilityId = id;
        this.name = name;
        this.address = address;
        this.type = type;
        this.departments = departments;
    }

    public Long getFacilityId() { return facilityId; }
    public List<String> getDepartments() { return departments; }

    public Map<String, Boolean> getAvailability() {
        return availability;
    }
}