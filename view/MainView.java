package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.Person;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * MainView - The primary application dashboard.
 * Features a professional header and tabbed navigation based on user roles.
 */
public class MainView extends JFrame {
    
    private SystemController controller;
    
    // Professional Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185); // Professional Blue
    private final Color COLOR_LOGOUT = new Color(192, 57, 43);   // Soft Red
    private final Color COLOR_TEXT_LIGHT = Color.WHITE;
    private final Font FONT_HEADER = new Font("Arial", Font.BOLD, 16);
    private final Font FONT_USER_INFO = new Font("Arial", Font.PLAIN, 13);

    public MainView(SystemController controller) {
        this.controller = controller;
        initializeUI();
    }

    private void initializeUI() {
        String role = controller.getCurrentUserRole();
        Person user = controller.getCurrentUser();
        String name = (user != null) ? user.getName() : "User";

        // Window configuration
        setTitle("HMS | " + name + " (" + role + ")");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. Header Bar ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        // System Title (Left)
        JLabel systemLabel = new JLabel("HOSPITAL MANAGEMENT SYSTEM");
        systemLabel.setFont(FONT_HEADER);
        systemLabel.setForeground(COLOR_TEXT_LIGHT);
        headerPanel.add(systemLabel, BorderLayout.WEST);

        // User Info and Logout (Right)
        JPanel rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        rightHeaderPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome: " + name + " | Role: " + role);
        welcomeLabel.setFont(FONT_USER_INFO);
        welcomeLabel.setForeground(COLOR_TEXT_LIGHT);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.setBackground(COLOR_LOGOUT);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> performLogout());

        rightHeaderPanel.add(welcomeLabel);
        rightHeaderPanel.add(logoutBtn);
        headerPanel.add(rightHeaderPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Main Navigation Area (Tabs) ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        
        // Populate modules based on user authorization
        configureModules(tabs, role);

        add(tabs, BorderLayout.CENTER);
    }

    /**
     * Logic for dynamic module loading based on user roles.
     */
    private void configureModules(JTabbedPane tabs, String role) {
        
        // Admin / Administrator Role
        if ("Admin".equals(role) || "Administrator".equals(role)) {
            tabs.addTab("Dashboard", new DashboardPanel(controller));
            tabs.addTab("Staff Management", new StaffPanel(controller));
            tabs.addTab("Patient Database", new PatientPanel(controller));
            tabs.addTab("All Appointments", new AppointmentPanel(controller));
            tabs.addTab("Prescription Audit", new PrescriptionPanel(controller));
            tabs.addTab("Referral Audit", new ReferralPanel(controller));
            tabs.addTab("System Logs", new AuditLogPanel());
        }
        
        // Medical Professionals (Doctors/Clinicians)
        else if ("MedicalProfessional".equals(role) || "Clinician".equals(role)) {
            tabs.addTab("Work Schedule", new AppointmentPanel(controller));
            tabs.addTab("Patient Records", new PatientPanel(controller));
            tabs.addTab("Prescriptions", new PrescriptionPanel(controller));
            tabs.addTab("Referrals", new ReferralPanel(controller));
        }
        
        // Nursing Staff
        else if ("Nurse".equals(role)) {
            tabs.addTab("Patient Care", new PatientPanel(controller));
            tabs.addTab("Prescriptions", new PrescriptionPanel(controller));
            tabs.addTab("Schedule", new AppointmentPanel(controller));
        }

        // Patient Role
        else if ("Patient".equals(role)) {
            tabs.addTab("My Appointments", new AppointmentPanel(controller));
            tabs.addTab("My Prescriptions", new PrescriptionPanel(controller));
            tabs.addTab("My Referrals", new ReferralPanel(controller));
            tabs.addTab("Personal Profile", new ProfilePanel(controller));
        }

        // Front Desk / Receptionist
        else if ("Receptionist".equals(role)) {
            tabs.addTab("Booking Management", new AppointmentPanel(controller));
            tabs.addTab("Patient Registration", new PatientPanel(controller));
        }
        
        // Default / Unknown Roles
        else {
            JPanel fallbackPanel = new JPanel(new GridBagLayout());
            fallbackPanel.add(new JLabel("No modules assigned to role: " + role));
            tabs.addTab("Home", fallbackPanel);
        }
    }

    /**
     * Confirms and executes logout procedure.
     */
    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this, 
            "Are you sure you want to end your session?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            // Return to login screen with a clean controller state
            new LoginDialog(new SystemController());
        }
    }
}