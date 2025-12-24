package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.Person;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * ProfilePanel - User profile management interface.
 * Allows users to view their account details and update contact information.
 */
public class ProfilePanel extends JPanel {
    
    private SystemController controller;
    
    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_CARD = Color.WHITE;
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 22);
    private final Font FONT_LABEL = new Font("Arial", Font.BOLD, 13);
    private final Font FONT_FIELD = new Font("Arial", Font.PLAIN, 14);

    public ProfilePanel(SystemController controller) {
        this.controller = controller;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(40, 60, 40, 60));

        Person user = controller.getCurrentUser();
        if (user == null) {
            add(new JLabel("Session Error: No user data found."), BorderLayout.CENTER);
            return;
        }

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 30, 0));

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        
        JLabel subtitleLabel = new JLabel("Manage your personal information and contact details");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- Profile Card (Form Area) ---
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(COLOR_CARD);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;

        // 1. Full Name (Read Only)
        addFormField(cardPanel, "Full Name", gbc, 0);
        JTextField nameField = createStyledTextField(user.getName(), false);
        gbc.gridy = 1;
        cardPanel.add(nameField, gbc);

        // 2. Role (Read Only)
        addFormField(cardPanel, "System Role", gbc, 2);
        JTextField roleField = createStyledTextField(controller.getCurrentUserRole(), false);
        gbc.gridy = 3;
        cardPanel.add(roleField, gbc);

        // 3. Email (Editable)
        addFormField(cardPanel, "Email Address", gbc, 4);
        JTextField emailField = createStyledTextField(user.getEmail(), true);
        gbc.gridy = 5;
        cardPanel.add(emailField, gbc);

        // 4. Phone (Editable)
        addFormField(cardPanel, "Contact Number", gbc, 6);
        JTextField phoneField = createStyledTextField(user.getContactInfo(), true);
        gbc.gridy = 7;
        cardPanel.add(phoneField, gbc);

        add(cardPanel, BorderLayout.CENTER);

        // --- Action Section ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 25));
        footerPanel.setOpaque(false);

        JButton saveBtn = new JButton("Update Profile");
        saveBtn.setPreferredSize(new Dimension(180, 45));
        saveBtn.setBackground(COLOR_PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        saveBtn.addActionListener(e -> {
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();
            
            if (newEmail.isEmpty() || newPhone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            controller.updatePatientProfile(newPhone, newEmail);
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        footerPanel.add(saveBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }

    /**
     * Helper to add a label for a form field.
     */
    private void addFormField(JPanel panel, String labelText, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        label.setForeground(new Color(100, 100, 100));
        gbc.gridy = row;
        panel.add(label, gbc);
    }

    /**
     * Helper to create styled text fields for the profile.
     */
    private JTextField createStyledTextField(String text, boolean editable) {
        JTextField field = new JTextField(text);
        field.setFont(FONT_FIELD);
        field.setEditable(editable);
        field.setPreferredSize(new Dimension(0, 35));
        
        if (editable) {
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(5, 10, 5, 10)
            ));
        } else {
            // Disabled style for read-only fields
            field.setBackground(new Color(245, 245, 245));
            field.setForeground(Color.GRAY);
            field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(5, 10, 5, 10)
            ));
        }
        return field;
    }
}