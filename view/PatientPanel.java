package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;

/**
 * PatientPanel - Management interface for patient records.
 * Features role-based access control and high-readability data tables.
 */
public class PatientPanel extends JPanel {
    private SystemController controller;
    private DefaultTableModel model;
    private JTable table;

    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 13);

    public PatientPanel(SystemController controller) {
        this.controller = controller;
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Patient Database Management");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        String[] cols = {"ID", "First Name", "Last Name", "DOB", "Gender", "Insurance"};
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

        // Customize Table Header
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

        // Access Control: Conditional buttons for administrative roles
        if ("Admin".equals(role) || "Receptionist".equals(role)) {
            JButton regBtn = createStyledButton("Register New", COLOR_PRIMARY);
            JButton editBtn = createStyledButton("Edit Patient", new Color(46, 204, 113));
            
            regBtn.addActionListener(e -> showDialog(null));
            editBtn.addActionListener(e -> handleEditAction());
            
            btnPanel.add(regBtn);
            btnPanel.add(editBtn);
        }

        JButton recordBtn = createStyledButton("View Records", new Color(52, 73, 94));
        JButton refreshBtn = createStyledButton("Refresh", new Color(127, 140, 141));

        recordBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                Long patientId = Long.parseLong(model.getValueAt(row, 0).toString());
                controller.getPatientMedicalRecord(patientId); 
            } else {
                JOptionPane.showMessageDialog(this, "Please select a patient from the list.");
            }
        });

        refreshBtn.addActionListener(e -> refreshTable());

        btnPanel.add(recordBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    /**
     * Helper to style buttons consistently.
     */
    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(130, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void handleEditAction() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            try {
                Long id = Long.parseLong(model.getValueAt(row, 0).toString());
                String f = model.getValueAt(row, 1).toString();
                String l = model.getValueAt(row, 2).toString();
                LocalDate dob = LocalDate.parse(model.getValueAt(row, 3).toString());
                String gen = model.getValueAt(row, 4).toString();
                String ins = model.getValueAt(row, 5).toString();
                
                Patient p = new Patient(id, f, l, dob, "N/A", gen, "", "", "N/A", ins, "", "", "", LocalDate.now());
                showDialog(p);
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Data Error: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a patient to edit.");
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        String role = controller.getCurrentUserRole();
        
        if ("Patient".equals(role)) {
            // Patients only see their own entry
            Patient p = (Patient) controller.getCurrentUser();
            if (p != null) addPatientToModel(p);
        } else {
            // Staff see all patients
            for (Patient p : controller.getPatients()) {
                addPatientToModel(p);
            }
        }
    }

    private void addPatientToModel(Patient p) {
        model.addRow(new Object[]{
            p.getPatientId(), p.getFirstName(), p.getLastName(), 
            p.getDateOfBirth(), p.getGender(), p.getInsuranceInfo()
        });
    }

    /**
     * Form Dialog for Registering or Updating Patient Info.
     */
    private void showDialog(Patient existing) {
        boolean isEdit = (existing != null);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField fName = new JTextField(isEdit ? existing.getFirstName() : "", 15);
        JTextField lName = new JTextField(isEdit ? existing.getLastName() : "", 15);
        JTextField dobField = new JTextField(isEdit ? existing.getDateOfBirth().toString() : "YYYY-MM-DD", 15);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        if(isEdit) genderBox.setSelectedItem(existing.getGender());
        JTextField insField = new JTextField(isEdit ? existing.getInsuranceInfo() : "None", 15);

        // Build Form Layout
        addFormField(formPanel, "First Name:", fName, gbc, 0);
        addFormField(formPanel, "Last Name:", lName, gbc, 1);
        addFormField(formPanel, "DOB:", dobField, gbc, 2);
        addFormField(formPanel, "Gender:", genderBox, gbc, 3);
        addFormField(formPanel, "Insurance:", insField, gbc, 4);

        int result = JOptionPane.showConfirmDialog(this, formPanel, 
                isEdit ? "Update Patient Profile" : "New Patient Registration", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Long id = isEdit ? existing.getPatientId() : System.currentTimeMillis();
                Patient newP = new Patient(id, fName.getText(), lName.getText(), 
                        LocalDate.parse(dobField.getText()), "N/A", 
                        (String)genderBox.getSelectedItem(), "", "", "N/A", 
                        insField.getText(), "", "", "", LocalDate.now());
                
                if (isEdit) {
                    controller.updatePatient(newP);
                } else {
                    controller.registerNewPatient(fName.getText(), lName.getText(), 
                            dobField.getText(), (String)genderBox.getSelectedItem());
                }
                refreshTable();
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