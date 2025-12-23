package com.hms.view;

import com.hms.controller.HMSController;
import com.hms.model.Prescription;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class PrescriptionPanel extends JPanel {
    private HMSController controller;
    private DefaultTableModel model;
    private JTable table; 

    public PrescriptionPanel(HMSController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        String[] cols = {"RX ID", "Patient ID", "Medication", "Dosage", "Status"};
        model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Issue");
        JButton editBtn = new JButton("Edit"); 
        JButton refreshBtn = new JButton("Refresh");

        String role = controller.getCurrentUserRole();
        // Only clinical staff can modify prescriptions
        if ("MedicalProfessional".equals(role) || "Clinician".equals(role)) {
            btnPanel.add(addBtn);
            btnPanel.add(editBtn);
            
            addBtn.addActionListener(e -> showDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    try {
                        Long id = Long.parseLong(model.getValueAt(row, 0).toString());
                        Long pid = Long.parseLong(model.getValueAt(row, 1).toString());
                        String med = model.getValueAt(row, 2).toString();
                        String dose = model.getValueAt(row, 3).toString();
                        String status = model.getValueAt(row, 4).toString();
                        
                        // placeholder object for dialog population
                        Prescription p = new Prescription(id, pid, 0L, LocalDate.now(), med, dose, "Daily", "7 days", 1, "Instr", "Pharm", status, LocalDate.now());
                        showDialog(p);
                    } catch(Exception ex) {}
                }
            });
        }

        btnPanel.add(refreshBtn);
        refreshBtn.addActionListener(e -> refreshData());
        add(btnPanel, BorderLayout.SOUTH);
        refreshData();
    }

    private void refreshData() {
        model.setRowCount(0);
        for (Prescription p : controller.getPrescriptionsForCurrentUser()) {
            model.addRow(new Object[]{p.getPrescriptionId(), p.getPatientId(), p.getMedicationName(), p.getDosage(), p.getStatus()});
        }
    }

    private void showDialog(Prescription existing) {
        boolean isEdit = (existing != null);
        
        String[] patOptions = controller.getPatients().stream().map(p -> p.getName() + " - " + p.getPatientId()).toArray(String[]::new);
        JComboBox<String> patBox = new JComboBox<>(patOptions);
        
        // if editing, lock patient selection
        if (isEdit) {
            for(int i=0; i<patBox.getItemCount(); i++) if(patBox.getItemAt(i).endsWith(" - "+existing.getPatientId())) patBox.setSelectedIndex(i);
            patBox.setEnabled(false);
        }

        JTextField medF = new JTextField(isEdit ? existing.getMedicationName() : "");
        JTextField doseF = new JTextField(isEdit ? existing.getDosage() : "");
        JTextArea instrF = new JTextArea(3, 20); 

        Object[] msg = {"Patient:", patBox, "Medication:", medF, "Dosage:", doseF, "Instructions:", new JScrollPane(instrF)};

        if (JOptionPane.showConfirmDialog(this, msg, isEdit ? "Edit RX" : "Issue RX", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String patIdStr = ((String)patBox.getSelectedItem()).split(" - ")[1];
                Long patId = Long.parseLong(patIdStr);
                
                if (isEdit) {
                    // Update existing
                    Prescription newP = new Prescription(existing.getPrescriptionId(), patId, 0L, LocalDate.now(), medF.getText(), doseF.getText(), "Daily", "7 days", 1, instrF.getText(), "Pharm", existing.getStatus(), LocalDate.now());
                    controller.updatePrescription(newP);
                } else {
                    // Create new
                    controller.addPrescription(patIdStr, medF.getText(), doseF.getText(), instrF.getText());
                }
                refreshData();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
}