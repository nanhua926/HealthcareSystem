package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.MedicalProfessional;
import com.hms.model.Referral;
import com.hms.model.UrgencyLevel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;

/**
 * ReferralPanel - Management interface for patient clinical referrals.
 * Allows clinicians to refer patients to specialists with urgency tracking.
 */
public class ReferralPanel extends JPanel {
    private SystemController controller;
    private DefaultTableModel model;
    private JTable table;

    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 13);

    public ReferralPanel(SystemController controller) {
        this.controller = controller;
        initializeUI();
        refreshData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Referral Management");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        String[] cols = {"Ref ID", "Patient ID", "To Specialist (ID)", "Urgency", "Status"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(FONT_TEXT);
        table.setSelectionBackground(new Color(232, 241, 250));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));

        // Styling the Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        // --- Button Section ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        btnPanel.setOpaque(false);

        String role = controller.getCurrentUserRole();
        // Permission check: Only clinicians/medical professionals can create referrals
        if ("MedicalProfessional".equals(role) || "Clinician".equals(role)) {
            JButton createBtn = createStyledButton("New Referral", COLOR_PRIMARY);
            createBtn.addActionListener(e -> showCreateDialog());
            btnPanel.add(createBtn);
        }

        JButton refreshBtn = createStyledButton("Refresh", new Color(127, 140, 141));
        refreshBtn.addActionListener(e -> refreshData());
        btnPanel.add(refreshBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    /**
     * Reusable helper to style control buttons.
     */
    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void refreshData() {
        model.setRowCount(0);
        for (Referral r : controller.getReferralsForCurrentUser()) {
            model.addRow(new Object[]{
                r.getReferralId(), 
                r.getPatientId(), 
                r.getSpecialistId(), 
                r.getUrgency(), 
                r.getStatus()
            });
        }
    }

    /**
     * Displays a clinical dialog for creating a new patient referral.
     */
    private void showCreateDialog() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 1. Fetch Patients and Specialists for selection
        String[] patOptions = controller.getPatients().stream()
                .map(p -> p.getName() + " - " + p.getPatientId()).toArray(String[]::new);
        String[] docOptions = controller.getMedicalProfessionals().stream()
                .map(c -> c.getName() + " - " + c.getEmployeeId()).toArray(String[]::new);

        JComboBox<String> patBox = new JComboBox<>(patOptions);
        JComboBox<String> specBox = new JComboBox<>(docOptions);
        JComboBox<UrgencyLevel> urgencyBox = new JComboBox<>(UrgencyLevel.values());
        
        JTextArea reasonArea = new JTextArea(4, 25);
        reasonArea.setFont(new Font("Arial", Font.PLAIN, 13));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(new LineBorder(new Color(200, 200, 200)));

        // 2. Build form layout
        addFormField(formPanel, "Patient:", patBox, gbc, 0);
        addFormField(formPanel, "Refer To Specialist:", specBox, gbc, 1);
        addFormField(formPanel, "Urgency Level:", urgencyBox, gbc, 2);
        
        gbc.gridy = 3; gbc.gridx = 0;
        formPanel.add(new JLabel("Clinical Reason:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(reasonScroll, gbc);

        // 3. Confirm and process
        int result = JOptionPane.showConfirmDialog(this, formPanel, 
                "Create Clinical Referral", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                // Extract IDs from dropdown strings (format: "Name - ID")
                Long patId = Long.parseLong(((String)patBox.getSelectedItem()).split(" - ")[1]);
                Long specId = Long.parseLong(((String)specBox.getSelectedItem()).split(" - ")[1]);
                Long currentDocId = ((MedicalProfessional)controller.getCurrentUser()).getEmployeeId();
                
                Referral r = new Referral(
                    System.currentTimeMillis(),
                    patId,
                    currentDocId,
                    specId,
                    LocalDate.now(),
                    urgencyBox.getSelectedItem().toString(),
                    reasonArea.getText(),
                    "PENDING", "", ""
                );
                
                controller.createReferral(r);
                refreshData();
            } catch(Exception e) {
                JOptionPane.showMessageDialog(this, "Creation Failed: " + e.getMessage(), 
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addFormField(JPanel panel, String label, JComponent comp, GridBagConstraints gbc, int row) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(comp, gbc);
    }
}