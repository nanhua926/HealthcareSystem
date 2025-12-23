package com.hms.view;

import com.hms.controller.HMSController;
import com.hms.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class PatientPanel extends JPanel {
    private HMSController controller;
    private DefaultTableModel model;
    private JTable table;

    public PatientPanel(HMSController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());

        String[] cols = {"ID", "Name", "Surname", "DOB", "Gender", "Insurance"};
        model = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton regBtn = new JButton("Register");
        JButton editBtn = new JButton("Edit"); 
        JButton recordBtn = new JButton("Records");
        JButton refreshBtn = new JButton("Refresh");

        String role = controller.getCurrentUserRole();

        // Access Control: Only Admin or Receptionist can modify patient data
        if ("Admin".equals(role) || "Receptionist".equals(role)) {
            btnPanel.add(regBtn);
            btnPanel.add(editBtn);
            
            regBtn.addActionListener(e -> showDialog(null));
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    try {
                        Long id = Long.parseLong(model.getValueAt(row, 0).toString());
                        String f = model.getValueAt(row, 1).toString();
                        String l = model.getValueAt(row, 2).toString();
                        LocalDate dob = LocalDate.parse(model.getValueAt(row, 3).toString());
                        String gen = model.getValueAt(row, 4).toString();
                        String ins = model.getValueAt(row, 5).toString();
                        
                        // create temp object for the dialog
                        Patient p = new Patient(id, f, l, dob, "N/A", gen, "", "", "", ins, "", "", "", LocalDate.now());
                        showDialog(p);
                    } catch(Exception ex) {}
                }
            });
        }

        btnPanel.add(recordBtn);
        recordBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) controller.getPatientMedicalRecord(Long.parseLong(model.getValueAt(row,0).toString())); 
            else JOptionPane.showMessageDialog(this, "Select patient.");
        });

        btnPanel.add(refreshBtn);
        refreshBtn.addActionListener(e -> refreshTable());
        add(btnPanel, BorderLayout.SOUTH);
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        // Patients view own data; Staff view all
        if ("Patient".equals(controller.getCurrentUserRole())) {
            Patient p = (Patient) controller.getCurrentUser();
            model.addRow(new Object[]{p.getPatientId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth(), p.getGender(), p.getInsuranceInfo()});
        } else {
            for (Patient p : controller.getPatients()) model.addRow(new Object[]{p.getPatientId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth(), p.getGender(), p.getInsuranceInfo()});
        }
    }

    private void showDialog(Patient existing) {
        boolean isEdit = (existing != null);
        JTextField fName = new JTextField(isEdit ? existing.getFirstName() : "");
        JTextField lName = new JTextField(isEdit ? existing.getLastName() : "");
        JTextField dob = new JTextField(isEdit ? existing.getDateOfBirth().toString() : "2000-01-01");
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female"});
        if(isEdit) genderBox.setSelectedItem(existing.getGender());
        JTextField insF = new JTextField(isEdit ? existing.getInsuranceInfo() : "None");

        Object[] msg = {"First Name:", fName, "Last Name:", lName, "DOB:", dob, "Gender:", genderBox, "Insurance:", insF};

        if (JOptionPane.showConfirmDialog(this, msg, isEdit ? "Edit Patient" : "Register", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Long id = isEdit ? existing.getPatientId() : System.currentTimeMillis();
                // note: using simplified constructor for UI flow
                Patient newP = new Patient(id, fName.getText(), lName.getText(), LocalDate.parse(dob.getText()), "N/A", (String)genderBox.getSelectedItem(), "", "", "Addr", insF.getText(), "", "", "", LocalDate.now());
                
                if (isEdit) controller.updatePatient(newP);
                else controller.registerNewPatient(fName.getText(), lName.getText(), dob.getText(), (String)genderBox.getSelectedItem());
                
                refreshTable();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }
}