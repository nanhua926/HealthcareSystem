package com.hms.controller;

import com.hms.model.*;
import com.hms.data.CsvDataManager;
import com.hms.services.ReferralManager; 

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HMSController {
    
    private CsvDataManager dataManager;
    private ReferralManager referralManager; // commented out as requested

    private List<Patient> patients;
    private List<MedicalProfessional> medicalProfessionals; 
    private List<Staff> staffMembers;
    private List<Appointment> appointments;
    private List<Prescription> prescriptions;

    private Person currentUser;
    private String currentUserRole; 

    public HMSController() {
        this.dataManager = new CsvDataManager();
        // this.referralManager = ReferralManager.getInstance(); 
        loadAllData();
    }

    public void loadAllData() {
        System.out.println("--- Loading Data ---");
        this.patients = dataManager.loadPatients();
        this.medicalProfessionals = dataManager.loadMedicalProfessionals(); 
        this.staffMembers = dataManager.loadStaff();
        this.appointments = dataManager.loadAppointments();
        this.prescriptions = dataManager.loadPrescriptions(); 
        
        System.out.println("Loaded " + prescriptions.size() + " prescriptions.");
    }

    public boolean login(String inputId) {
        if (inputId == null || inputId.trim().isEmpty()) return false;
        
        String raw = inputId.trim();
        String upper = raw.toUpperCase(); // normalize for prefix check
        
        // 1. Parse numeric ID (strip non-digits)
        Long targetId = 0L;
        try {
            String digits = raw.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) return false;
            targetId = Long.parseLong(digits);
        } catch (Exception e) { return false; }
        
        System.out.println("--- Login Debug ---");
        System.out.println("Input: " + raw + " -> Target ID: " + targetId);

        // 2. Prefix Routing (optimize search scope)
        boolean checkPatient = true;
        boolean checkMedic = true;
        boolean checkStaff = true;

        if (upper.startsWith("P")) {

            checkMedic = false;
            checkStaff = false;
        } else if (upper.startsWith("C") || upper.startsWith("D") || upper.startsWith("M")) {
            // C/D/M: check medical professionals
            checkPatient = false;
            checkStaff = false;
        } else if (upper.startsWith("S") || upper.startsWith("A") || upper.startsWith("N") || upper.startsWith("R")) {
            // S/A/N/R: check admin/staff/nurse
            checkPatient = false;
            checkMedic = false;
        }
        
        // 3. Execute Search
        
        // --- Search Staff ---
        if (checkStaff) {
            for (Staff s : staffMembers) {
                if (s.getStaffId().equals(targetId)) {
                    this.currentUser = s;
                    this.currentUserRole = s.getRole(); // role from CSV
                    System.out.println("Login Success: Staff - " + s.getName() + " [" + s.getRole() + "]");
                    return true;
                }
            }
        }

        // --- Search Medical Professionals ---
        if (checkMedic) {
            for (MedicalProfessional m : medicalProfessionals) {
                if (m.getEmployeeId().equals(targetId)) {
                    this.currentUser = m;
                    this.currentUserRole = "MedicalProfessional"; 
                    System.out.println("Login Success: Doctor - " + m.getName());
                    return true;
                }
            }
        }

        // --- Search Patients ---
        if (checkPatient) {
            for (Patient p : patients) {
                if (p.getPatientId().equals(targetId)) {
                    this.currentUser = p;
                    this.currentUserRole = "Patient";
                    System.out.println("Login Success: Patient - " + p.getName());
                    return true;
                }
            }
        }

        System.out.println("Login Failed: ID " + targetId + " not found in target groups.");
        return false;
    }

    public void updatePrescription(Prescription newP) {
        for (int i = 0; i < prescriptions.size(); i++) {
            if (prescriptions.get(i).getPrescriptionId().equals(newP.getPrescriptionId())) {
                prescriptions.set(i, newP);
                break;
            }
        }
        dataManager.writeAllPrescriptions(prescriptions);
        logAction("Prescription updated: " + newP.getPrescriptionId());
    }

    public void updateStaff(Staff newS) {
        for (int i = 0; i < staffMembers.size(); i++) {
            if (staffMembers.get(i).getStaffId().equals(newS.getStaffId())) {
                staffMembers.set(i, newS);
                break;
            }
        }
        dataManager.writeAllStaff(staffMembers);
        logAction("Staff updated: " + newS.getStaffId());
    }

    public void updatePatient(Patient newP) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getPatientId().equals(newP.getPatientId())) {
                patients.set(i, newP);
                break;
            }
        }
        dataManager.writeAllPatients(patients);
        logAction("Patient details updated: " + newP.getPatientId());
    }

    public void updateAppointment(Appointment newA) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getAppointmentId().equals(newA.getAppointmentId())) {
                appointments.set(i, newA);
                break;
            }
        }
        dataManager.writeAllAppointments(appointments);
        logAction("Appointment updated: " + newA.getAppointmentId());
    }

    public void deleteStaff(String idStr) {

        Long targetId;
        try {
            targetId = Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            System.err.println("Invalid Staff ID for deletion: " + idStr);
            return;
        }


        boolean removed = staffMembers.removeIf(s -> s.getStaffId().equals(targetId));

        // persist changes if successful
        if (removed) {
            dataManager.writeAllStaff(staffMembers);
            logAction("Staff deleted: " + targetId);
            System.out.println("Staff " + targetId + " deleted successfully.");
        } else {
            System.out.println("Staff ID " + targetId + " not found.");
        }
    }


    // --- Prescription Management ---
    public List<Prescription> getPrescriptionsForCurrentUser() {
        if ("Patient".equals(currentUserRole)) {
            Patient p = (Patient) currentUser;
            return prescriptions.stream()
                // Long ID comparison using equals()
                .filter(pre -> pre.getPatientId().equals(p.getPatientId()))
                .collect(Collectors.toList());
        }
        return prescriptions;
    }

    public void addPrescription(String patIdStr, String medName, String dosage, String instructions) {
        // generate ID based on timestamp
        Long newId = System.currentTimeMillis();
        Long patId = parseLongSafe(patIdStr);
        Long docId = (currentUser instanceof MedicalProfessional) ? 
                     ((MedicalProfessional)currentUser).getEmployeeId() : 0L;

        // construct object (adapting to new signature)
        // Order: id, pid, mpId, date, medName, dosage, freq, duration(String), qty, instruct, pharmacy, status, issue
        Prescription p = new Prescription(
            newId,
            patId,
            docId, 
            LocalDate.now(), 
            medName, 
            dosage, 
            "Daily", 
            "7 days",
            1, 
            instructions, 
            "Hospital Pharm", 
            "Issued", 
            LocalDate.now()
        );
        
        prescriptions.add(p);
        dataManager.writeAllPrescriptions(prescriptions);
        logAction("Prescription issued: " + p.getPrescriptionId());
    }

    // --- Referral Management ---
    public List<Referral> getReferralsForCurrentUser() {
        List<Referral> all = dataManager.loadReferrals(); 
        
        if ("Patient".equals(currentUserRole)) {
            Patient p = (Patient) currentUser;
            return all.stream()
                .filter(r -> r.getPatientId().equals(p.getPatientId()))
                .collect(Collectors.toList());
        }
        
        if ("MedicalProfessional".equals(currentUserRole)) {
            MedicalProfessional c = (MedicalProfessional) currentUser;
            return all.stream()
                .filter(r -> r.getReferringGPId().equals(c.getEmployeeId()) 
                          || r.getSpecialistId().equals(c.getEmployeeId()))
                .collect(Collectors.toList());
        }
        
        return all;
    }
    
    public void createReferral(Referral r) {
        // write directly to file
        List<Referral> all = dataManager.loadReferrals();
        all.add(r);
        dataManager.writeAllReferrals(all);
        logAction("Referral created: " + r.getReferralId());
    }

    // --- Appointment Management ---
    public List<Appointment> getAppointmentsForCurrentUser() {
        if (currentUser == null) return new ArrayList<>();
        
        if ("Patient".equals(currentUserRole)) {
            Patient p = (Patient) currentUser;
            return appointments.stream()
                .filter(a -> a.getPatientId().equals(p.getPatientId()))
                .collect(Collectors.toList());
        } else if (currentUser instanceof MedicalProfessional) {
             MedicalProfessional c = (MedicalProfessional) currentUser;
             return appointments.stream()
                 .filter(a -> a.getMedicalProfessionalId().equals(c.getEmployeeId()))
                 .collect(Collectors.toList());
        }
        return appointments;
    }

    public void createAppointment(Appointment a) {
        appointments.add(a);
        dataManager.writeAllAppointments(appointments);
        logAction("Appt created: " + a.getAppointmentId());
    }

    public void cancelAppointment(String inputId) {
        Long id = parseLongSafe(inputId);
        appointments.removeIf(a -> a.getAppointmentId().equals(id));
        dataManager.writeAllAppointments(appointments);
        logAction("Appt cancelled: " + id);
    }
    
    // --- Staff/Patient Management ---
    public void addStaff(String f, String l, String role, String dept) {
        Long newId = System.currentTimeMillis();
        Staff s = new Staff(newId, f, l, role, dept, 101L, "", "", "Active", LocalDate.now(), "Manager", "L1");
        staffMembers.add(s);
        dataManager.writeAllStaff(staffMembers);
    }
    
    public void registerNewPatient(String f, String l, String dobStr, String gender) {
        Long newId = System.currentTimeMillis();
        // adapt to new Patient constructor
        // id, first, last, dob, nhs, gender, phone, email, addr, insurance, history, emergName, emergPhone, regDate
        Patient p = new Patient(
            newId, f, l, LocalDate.parse(dobStr), 
            "NHS-"+newId, gender, "", "", "Unknown Address", 
            "None", "None",
            "Emerg", "000", 
            LocalDate.now()
        );
        patients.add(p);
        dataManager.writeAllPatients(patients);
    }

    // Helpers
    public Person getCurrentUser() { return currentUser; }
    public String getCurrentUserRole() { return currentUserRole; }
    public List<Patient> getPatients() { return patients; }
    public List<Staff> getStaffMembers() { return staffMembers; }
    public List<MedicalProfessional> getMedicalProfessionals() { return medicalProfessionals; }
    
    public void logAction(String action) {
        try(PrintWriter pw = new PrintWriter(new FileWriter("data/audit_log.txt", true))) {
            pw.println(LocalDateTime.now() + " - " + action);
        } catch(IOException e) {}
    }

    private Long parseLongSafe(String s) {
        try {
            String digits = s.replaceAll("[^0-9]", "");
            return Long.parseLong(digits);
        } catch (Exception e) { return 0L; }
    }

    public MedicalRecord getPatientMedicalRecord(Long patientId) {

        MedicalRecord record = new MedicalRecord(System.currentTimeMillis(), patientId);


        
        // add appointments
        for (Appointment a : this.appointments) {
            if (a.getPatientId().equals(patientId)) {
                record.addAppointment(a);
            }
        }

        // add prescriptions
        for (Prescription p : this.prescriptions) {
            if (p.getPatientId().equals(patientId)) {
                record.addPrescription(p);
            }
        }
        
        // add referrals (fetch fresh list)
        List<Referral> allReferrals = dataManager.loadReferrals();
        for (Referral r : allReferrals) {
            if (r.getPatientId().equals(patientId)) {
                record.addReferral(r);
            }
        }

        return record;
    }

    public void updatePatientProfile(String newPhone, String newEmail) {
        // 1. role check
        if (currentUser instanceof Patient) {
            Patient p = (Patient) currentUser;
            
            // 2. update memory object (via setter)
            p.setContactInfo(newPhone);
            p.setEmail(newEmail);
            
            // 3. persist to CSV
            dataManager.writeAllPatients(patients); 
            
            logAction("Patient profile updated: " + p.getPatientId());
        } else {
            System.out.println("Error: Current user is not a patient.");
        }
    }
}