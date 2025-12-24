package com.hms.view;

import com.hms.controller.SystemController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * LoginDialog - The entry point of the HMS application.
 * Designed using standard Java Swing components.
 */
public class LoginDialog extends JFrame {
    private SystemController controller;
    private JTextField idField;
    private JButton loginBtn;

    // Define standard theme colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185); // Professional Blue
    private final Color COLOR_BG = Color.WHITE;
    private final Color COLOR_TEXT = new Color(50, 50, 50);

    public LoginDialog(SystemController controller) {
        this.controller = controller;
        initializeUI();
    }

    private void initializeUI() {
        // Window settings
        setTitle("Hospital Management System - Login");
        setSize(420, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main container with padding (Standard EmptyBorder)
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(mainPanel);

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("HMS LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(COLOR_TEXT);
        
        JLabel subLabel = new JLabel("Please enter your credentials", SwingConstants.CENTER);
        subLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subLabel.setForeground(Color.GRAY);
        
        headerPanel.add(titleLabel);
        headerPanel.add(subLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Form Section (Using GridBagLayout for professional alignment) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0); // Vertical spacing between components
        gbc.gridx = 0;

        // Label for User ID
        JLabel idLabel = new JLabel("User ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridy = 0;
        formPanel.add(idLabel, gbc);

        // Input field for User ID
        idField = new JTextField();
        idField.setPreferredSize(new Dimension(0, 35));
        idField.setFont(new Font("Arial", Font.PLAIN, 14));
        // Simple line border for a modern look
        idField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(0, 10, 0, 10)
        ));
        gbc.gridy = 1;
        formPanel.add(idField, gbc);

        // Help text/hint
        JLabel hintLabel = new JLabel("Ex: P001 (Patient), C002 (Clinician), ST001 (Staff)");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(150, 150, 150));
        gbc.gridy = 2;
        formPanel.add(hintLabel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // --- Button Section ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        loginBtn = new JButton("Login");
        loginBtn.setPreferredSize(new Dimension(0, 45));
        loginBtn.setBackground(COLOR_PRIMARY);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false); // Remove the focus rectangle
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Event handling
        loginBtn.addActionListener(e -> performLogin());
        
        // Key binding: Press "Enter" to trigger login button
        this.getRootPane().setDefaultButton(loginBtn);

        footerPanel.add(loginBtn, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Handles the login logic when button is clicked or Enter is pressed.
     */
    private void performLogin() {
        String id = idField.getText().trim();
        
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "User ID field cannot be empty.", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (controller.login(id)) {
            // Success: close login dialog and open MainView
            this.dispose();
            new MainView(controller).setVisible(true);
        } else {
            // Failure: show error feedback
            JOptionPane.showMessageDialog(this, 
                "Authentication failed. User ID not found.", 
                "Login Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}