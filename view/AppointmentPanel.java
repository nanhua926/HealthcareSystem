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
import java.time.LocalTime;

/**
 * AppointmentPanel - Management interface for hospital appointments.
 * Follows a consistent professional theme using standard Swing classes.
 */
public class AppointmentPanel extends JPanel {
    private SystemController controller;
    private DefaultTableModel model;
    private JTable table;

    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 13);

    public AppointmentPanel(SystemController controller) {
        this.controller = controller;
        setupLayout();
        refreshData();
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Appointment Management");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        String[] cols = {"ID", "Date", "Time", "Patient ID", "Dr ID", "Status", "Notes"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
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

        JButton bookBtn = createStyledButton("Book New", COLOR_PRIMARY);
        JButton editBtn = createStyledButton("Edit Selection", new Color(46, 204, 113)); // Success Green
        JButton cancelBtn = createStyledButton("Cancel Appt", new Color(231, 76, 60)); // Danger Red
        JButton refreshBtn = createStyledButton("Refresh", new Color(127, 140, 141)); // Neutral Gray

        // Logic for buttons
        bookBtn.addActionListener(e -> showDialog(null));
        
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                try {
                    Long id = Long.parseLong(model.getValueAt(row, 0).toString());
                    LocalDate date = LocalDate.parse(model.getValueAt(row, 1).toString());
                    LocalTime time = LocalTime.parse(model.getValueAt(row, 2).toString());
                    Long pid = Long.parseLong(model.getValueAt(row, 3).toString());
                    Long did = Long.parseLong(model.getValueAt(row, 4).toString());
                    AppointmentStatus status = AppointmentStatus.valueOf(model.getValueAt(row, 5).toString());
                    String notes = (String) model.getValueAt(row, 6);
                    
                    Appointment oldAppt = new Appointment(id, pid, did, date, time, "General", status, notes);
                    showDialog(oldAppt);
                } catch(Exception ex) { 
                    JOptionPane.showMessageDialog(this, "Error parsing data: " + ex.getMessage()); 
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an appointment from the table.");
            }
        });

        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String idStr = model.getValueAt(row, 0).toString();
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to cancel Appointment #" + idStr + "?", 
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if(confirm == JOptionPane.YES_OPTION) {
                    controller.cancelAppointment(idStr);
                    refreshData();
                }
            }
        });

        refreshBtn.addActionListener(e -> refreshData());

        btnPanel.add(refreshBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(editBtn);
        btnPanel.add(bookBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void refreshData() {
        model.setRowCount(0);
        for (Appointment a : controller.getAppointmentsForCurrentUser()) {
            model.addRow(new Object[]{
                a.getAppointmentId(), a.getAppointmentDate(), a.getAppointmentTime(),
                a.getPatientId(), a.getMedicalProfessionalId(), a.getStatus(), a.getNotes()
            });
        }
    }

    /**
     * Shows the input form for creating or editing an appointment.
     */
    private void showDialog(Appointment existing) {
        boolean isEdit = (existing != null);
        
        // Form Panel setup
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Components
        String[] patOptions = controller.getPatients().stream()
                .map(p -> p.getName() + " - " + p.getPatientId()).toArray(String[]::new);
        String[] docOptions = controller.getMedicalProfessionals().stream()
                .map(c -> c.getName() + " - " + c.getEmployeeId()).toArray(String[]::new);
        
        JComboBox<String> patBox = new JComboBox<>(patOptions);
        JComboBox<String> docBox = new JComboBox<>(docOptions);
        
        // Pre-fill and role-based locking
        if (isEdit) {
            setSelectedId(patBox, existing.getPatientId());
            setSelectedId(docBox, existing.getMedicalProfessionalId());
            patBox.setEnabled(false);
            docBox.setEnabled(false);
        } else {
            String role = controller.getCurrentUserRole();
            Person user = controller.getCurrentUser();
            if ("Patient".equals(role)) { 
                setSelectedId(patBox, ((Patient)user).getPatientId()); 
                patBox.setEnabled(false); 
            } else if ("MedicalProfessional".equals(role)) { 
                setSelectedId(docBox, ((MedicalProfessional)user).getEmployeeId()); 
                docBox.setEnabled(false); 
            }
        }

        JTextField dateF = new JTextField(isEdit ? existing.getAppointmentDate().toString() : LocalDate.now().plusDays(1).toString());
        JTextField timeF = new JTextField(isEdit ? existing.getAppointmentTime().toString() : "09:00");
        JTextField notesF = new JTextField(isEdit ? existing.getNotes() : "");

        // Build the layout
        addFormField(formPanel, "Patient:", patBox, gbc, 0);
        addFormField(formPanel, "Doctor:", docBox, gbc, 1);
        addFormField(formPanel, "Date (YYYY-MM-DD):", dateF, gbc, 2);
        addFormField(formPanel, "Time (HH:MM):", timeF, gbc, 3);
        addFormField(formPanel, "Notes:", notesF, gbc, 4);

        int result = JOptionPane.showConfirmDialog(this, formPanel, 
                isEdit ? "Update Appointment Details" : "Book New Appointment", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Long patId = extractId((String) patBox.getSelectedItem());
                Long docId = extractId((String) docBox.getSelectedItem());
                Long id = isEdit ? existing.getAppointmentId() : System.currentTimeMillis();
                AppointmentStatus status = isEdit ? existing.getStatus() : AppointmentStatus.SCHEDULED;

                Appointment newAppt = new Appointment(id, patId, docId, 
                        LocalDate.parse(dateF.getText()), 
                        LocalTime.parse(timeF.getText()), 
                        "General", status, notesF.getText());
                
                if (isEdit) controller.updateAppointment(newAppt);
                else controller.createAppointment(newAppt);
                
                refreshData();
            } catch(Exception e) { 
                JOptionPane.showMessageDialog(this, "Validation Error: " + e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE); 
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

    private Long extractId(String s) { 
        if(s != null && s.contains(" - ")) return Long.parseLong(s.split(" - ")[1]); 
        return 0L; 
    }

    private void setSelectedId(JComboBox<String> box, Long id) { 
        for(int i = 0; i < box.getItemCount(); i++) {
            if(box.getItemAt(i).endsWith(" - " + id)) {
                box.setSelectedIndex(i);
                break;
            }
        }
    }
}