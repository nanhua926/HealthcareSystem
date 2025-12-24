package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.Prescription;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;

/**
 * PrescriptionPanel - Interface for managing and auditing medical prescriptions.
 * Provides role-based access for clinicians to issue and modify medications.
 */
public class PrescriptionPanel extends JPanel {
    private SystemController controller;
    private DefaultTableModel model;
    private JTable table;

    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_SUCCESS = new Color(46, 204, 113);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 13);

    public PrescriptionPanel(SystemController controller) {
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

        JLabel titleLabel = new JLabel("Prescription Management");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        String[] cols = {"RX ID", "Patient ID", "Medication", "Dosage", "Status"};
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

        // Customize Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        // --- Button Section (Bottom) ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        btnPanel.setOpaque(false);

        String role = controller.getCurrentUserRole();
        
        // Authorization check for clinical functions
        if ("MedicalProfessional".equals(role) || "Clinician".equals(role)) {
            JButton addBtn = createStyledButton("Issue New RX", COLOR_PRIMARY);
            JButton editBtn = createStyledButton("Edit RX", COLOR_SUCCESS);

            addBtn.addActionListener(e -> showDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    handleEditRequest(row);
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a prescription record to edit.");
                }
            });

            btnPanel.add(addBtn);
            btnPanel.add(editBtn);
        }

        JButton refreshBtn = createStyledButton("Refresh", new Color(127, 140, 141));
        refreshBtn.addActionListener(e -> refreshData());
        btnPanel.add(refreshBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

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

    private void handleEditRequest(int row) {
        try {
            Long id = Long.parseLong(model.getValueAt(row, 0).toString());
            Long pid = Long.parseLong(model.getValueAt(row, 1).toString());
            String med = (String) model.getValueAt(row, 2);
            String dose = (String) model.getValueAt(row, 3);
            String status = (String) model.getValueAt(row, 4);
            
            // Create a temporary object to hold current values for the dialog
            Prescription p = new Prescription(id, pid, 0L, LocalDate.now(), med, 
                                             dose, "Daily", "7 days", 1, "", 
                                             "General", status, LocalDate.now());
            showDialog(p);
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error retrieving data: " + ex.getMessage());
        }
    }

    private void refreshData() {
        model.setRowCount(0);
        for (Prescription p : controller.getPrescriptionsForCurrentUser()) {
            model.addRow(new Object[]{
                p.getPrescriptionId(), p.getPatientId(), 
                p.getMedicationName(), p.getDosage(), p.getStatus()
            });
        }
    }

    /**
     * Shows the input form for Issuing or Editing a Prescription.
     */
    private void showDialog(Prescription existing) {
        boolean isEdit = (existing != null);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Fetch patient list for the dropdown
        String[] patOptions = controller.getPatients().stream()
                .map(p -> p.getName() + " - " + p.getPatientId()).toArray(String[]::new);
        JComboBox<String> patBox = new JComboBox<>(patOptions);
        
        if (isEdit) {
            // Locate and select current patient
            for(int i=0; i < patBox.getItemCount(); i++) {
                if(patBox.getItemAt(i).endsWith(" - " + existing.getPatientId())) {
                    patBox.setSelectedIndex(i);
                    break;
                }
            }
            patBox.setEnabled(false); // ID is immutable during edit
        }

        JTextField medF = new JTextField(isEdit ? existing.getMedicationName() : "", 15);
        JTextField doseF = new JTextField(isEdit ? existing.getDosage() : "", 15);
        
        JTextArea instrArea = new JTextArea(4, 20);
        instrArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        instrArea.setLineWrap(true);
        instrArea.setWrapStyleWord(true);
        JScrollPane instrScroll = new JScrollPane(instrArea);
        instrScroll.setBorder(new LineBorder(new Color(200, 200, 200)));

        // Layout the form
        addFormField(formPanel, "Select Patient:", patBox, gbc, 0);
        addFormField(formPanel, "Medication Name:", medF, gbc, 1);
        addFormField(formPanel, "Dosage Info:", doseF, gbc, 2);
        
        gbc.gridy = 3; gbc.gridx = 0;
        formPanel.add(new JLabel("Instructions:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(instrScroll, gbc);

        int result = JOptionPane.showConfirmDialog(this, formPanel, 
                isEdit ? "Edit Prescription Details" : "Issue New Prescription", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String selectedPatient = (String) patBox.getSelectedItem();
                String patIdStr = selectedPatient.split(" - ")[1];
                Long patId = Long.parseLong(patIdStr);
                
                if (isEdit) {
                    Prescription updated = new Prescription(existing.getPrescriptionId(), patId, 
                            0L, LocalDate.now(), medF.getText(), doseF.getText(), 
                            "Daily", "7 days", 1, instrArea.getText(), 
                            "General", existing.getStatus(), LocalDate.now());
                    controller.updatePrescription(updated);
                } else {
                    controller.addPrescription(patIdStr, medF.getText(), 
                                              doseF.getText(), instrArea.getText());
                }
                refreshData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Validation Failed: " + e.getMessage(), 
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