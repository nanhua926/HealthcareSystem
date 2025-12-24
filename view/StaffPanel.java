package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.Staff;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;

/**
 * StaffPanel - Human Resources management module for hospital staff.
 * Features strict security checks for administrative access and audit oversight.
 */
public class StaffPanel extends JPanel {
    private SystemController controller;
    private DefaultTableModel model;
    private JTable table;

    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_DANGER = new Color(231, 76, 60);
    private final Color COLOR_SUCCESS = new Color(46, 204, 113);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_TEXT = new Font("Arial", Font.PLAIN, 13);

    // Role Constants
    private static final String ROLE_ADMIN = "Admin";
    private static final String ROLE_ADMIN_FULL = "Administrator";

    public StaffPanel(SystemController controller) {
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

        JLabel titleLabel = new JLabel("Staff & Human Resources Management");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        add(headerPanel, BorderLayout.NORTH);

        // --- Table Section ---
        String[] cols = {"ID", "First Name", "Last Name", "Role", "Department"};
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

        // Permissions Check
        String myRole = controller.getCurrentUserRole();
        boolean isAdmin = ROLE_ADMIN.equalsIgnoreCase(myRole) || ROLE_ADMIN_FULL.equalsIgnoreCase(myRole);

        JButton addBtn = createStyledButton("Add Staff", COLOR_PRIMARY);
        JButton editBtn = createStyledButton("Edit Staff", COLOR_SUCCESS);
        JButton delBtn = createStyledButton("Delete Staff", COLOR_DANGER);
        JButton refreshBtn = createStyledButton("Refresh", new Color(127, 140, 141));
        JButton logBtn = createStyledButton("View Audit Logs", new Color(52, 73, 94));

        // Event Handlers
        addBtn.addActionListener(e -> showDialog(null, isAdmin));

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                handleEdit(row, isAdmin);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a staff member to edit.");
            }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                handleDelete(row, isAdmin);
            }
        });

        refreshBtn.addActionListener(e -> refreshTable());
        logBtn.addActionListener(e -> showLogs());

        // Assembly
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);
        btnPanel.add(refreshBtn);
        if (isAdmin) btnPanel.add(logBtn);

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

    private void handleEdit(int row, boolean isAdmin) {
        try {
            Long id = Long.parseLong(model.getValueAt(row, 0).toString());
            String f = model.getValueAt(row, 1).toString();
            String l = model.getValueAt(row, 2).toString();
            String r = model.getValueAt(row, 3).toString();
            String d = model.getValueAt(row, 4).toString();

            // Security Check: Non-admins cannot edit Admins
            if (!isAdmin && (r.equalsIgnoreCase(ROLE_ADMIN) || r.equalsIgnoreCase(ROLE_ADMIN_FULL))) {
                JOptionPane.showMessageDialog(this, "Permission Denied: Only Administrators can modify Admin profiles.", "Security Alert", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Staff s = new Staff(id, f, l, r, d, 0L, "", "", "Active", LocalDate.now(), "", "L1");
            showDialog(s, isAdmin);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error parsing staff data.");
        }
    }

    private void handleDelete(int row, boolean isAdmin) {
        String id = model.getValueAt(row, 0).toString();
        String targetRole = model.getValueAt(row, 3).toString();

        if (!isAdmin && (targetRole.equalsIgnoreCase(ROLE_ADMIN) || targetRole.equalsIgnoreCase(ROLE_ADMIN_FULL))) {
            JOptionPane.showMessageDialog(this, "Permission Denied: Only Administrators can remove Admin accounts.", "Security Alert", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Confirm deletion of Staff ID: " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            controller.deleteStaff(id);
            refreshTable();
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Staff s : controller.getStaffMembers()) {
            model.addRow(new Object[]{s.getStaffId(), s.getFirstName(), s.getLastName(), s.getRole(), s.getDepartment()});
        }
    }

    private void showLogs() {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get("data/audit_log.txt");
            if (java.nio.file.Files.exists(path)) {
                java.util.List<String> lines = java.nio.file.Files.readAllLines(path);
                JTextArea area = new JTextArea(20, 60);
                area.setFont(new Font("Monospaced", Font.PLAIN, 12));
                area.setEditable(false);
                area.setMargin(new Insets(10, 10, 10, 10));

                for (String line : lines) area.append(line + "\n");
                area.setCaretPosition(area.getDocument().getLength());
                
                JScrollPane scroll = new JScrollPane(area);
                scroll.setBorder(new LineBorder(new Color(200, 200, 200)));
                
                JOptionPane.showMessageDialog(this, scroll, "System Security Audit", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Audit log file not found.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error accessing log file: " + ex.getMessage());
        }
    }

    private void showDialog(Staff existing, boolean isAdmin) {
        boolean isEdit = (existing != null);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField fName = new JTextField(isEdit ? existing.getFirstName() : "", 15);
        JTextField lName = new JTextField(isEdit ? existing.getLastName() : "", 15);
        JTextField deptField = new JTextField(isEdit ? existing.getDepartment() : "General", 15);

        // Role filtering
        String[] roles = isAdmin ? new String[]{"Nurse", "Receptionist", "Admin", "Cleaner"} 
                                 : new String[]{"Nurse", "Receptionist", "Cleaner"};
        JComboBox<String> roleBox = new JComboBox<>(roles);
        if (isEdit) roleBox.setSelectedItem(existing.getRole());

        addFormField(formPanel, "First Name:", fName, gbc, 0);
        addFormField(formPanel, "Last Name:", lName, gbc, 1);
        addFormField(formPanel, "Staff Role:", roleBox, gbc, 2);
        addFormField(formPanel, "Department:", deptField, gbc, 3);

        int result = JOptionPane.showConfirmDialog(this, formPanel, 
                isEdit ? "Update Staff Member" : "Add New Staff Member", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                if (isEdit) {
                    Staff updated = new Staff(existing.getStaffId(), fName.getText(), lName.getText(), 
                            (String)roleBox.getSelectedItem(), deptField.getText(), 0L, "", "", 
                            "Active", LocalDate.now(), "", "L1");
                    controller.updateStaff(updated);
                } else {
                    controller.addStaff(fName.getText(), lName.getText(), 
                            (String)roleBox.getSelectedItem(), deptField.getText());
                }
                refreshTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error saving staff: " + e.getMessage());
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