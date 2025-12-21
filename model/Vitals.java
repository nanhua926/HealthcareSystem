package com.hms.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Vitals {
    private Long vitalsId;
    private Long patientId;
    private LocalDate date;
    private int heartRate;
    private String bloodPressure;
    private BigDecimal temperature;

    public Vitals(Long id, Long pid, LocalDate date, int hr, String bp, BigDecimal temp) {
        this.vitalsId = id;
        this.patientId = pid;
        this.date = date;
        this.heartRate = hr;
        this.bloodPressure = bp;
        this.temperature = temp;
    }
    public Long getVitalsId() { return vitalsId; }
    
    public String toCSVString() {
        return vitalsId + "," + patientId + "," + date + "," + heartRate + "," + bloodPressure + "," + temperature;
    }
}