package com.hms.view;

import com.hms.controller.SystemController;
import com.hms.model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DashboardPanel - Visual overview of system-wide and user-specific statistics.
 * Uses a card-based layout for clear data presentation.
 */
public class DashboardPanel extends JPanel {
    private SystemController controller;
    private JPanel statsContainer;
    private JLabel lastUpdatedLabel;

    // Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color COLOR_CARD_TEXT = new Color(44, 62, 80);

    public DashboardPanel(SystemController controller) {
        this.controller = controller;
        initializeUI();
        updateStats();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 25, 0));

        JLabel titleLabel = new JLabel("System Overview & Statistics");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(COLOR_CARD_TEXT);

        lastUpdatedLabel = new JLabel("Last updated: --:--:--");
        lastUpdatedLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        lastUpdatedLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(lastUpdatedLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- Stats Grid Section ---
        statsContainer = new JPanel(new GridLayout(2, 2, 25, 25)); // Grid with gaps
        statsContainer.setOpaque(false);
        add(statsContainer, BorderLayout.CENTER);

        // --- Footer Section ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 20));
        footerPanel.setOpaque(false);

        JButton refreshBtn = new JButton("Refresh Statistics");
        refreshBtn.setPreferredSize(new Dimension(180, 40));
        refreshBtn.setBackground(COLOR_PRIMARY);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 13));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        refreshBtn.addActionListener(e -> updateStats());
        
        footerPanel.add(refreshBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }

    /**
     * Re-calculates system metrics and rebuilds the stat cards.
     */
    private void updateStats() {
        statsContainer.removeAll();

        // Data Retrieval
        int totalPatients = controller.getPatients().size();
        int totalStaff = controller.getStaffMembers().size();
        
        long todayAppts = controller.getAppointmentsForCurrentUser().stream()
                .filter(a -> a.getAppointmentDate().equals(LocalDate.now()))
                .count();
        
        int totalScripts = controller.getPrescriptionsForCurrentUser().size();

        // Create Cards with professional muted colors
        statsContainer.add(createStatCard("Total Patients", String.valueOf(totalPatients), new Color(52, 152, 219)));
        statsContainer.add(createStatCard("Active Staff", String.valueOf(totalStaff), new Color(46, 204, 113)));
        statsContainer.add(createStatCard("Appointments Today", String.valueOf(todayAppts), new Color(243, 156, 18)));
        statsContainer.add(createStatCard("Total Prescriptions", String.valueOf(totalScripts), new Color(155, 89, 182)));

        // Update timestamp
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        lastUpdatedLabel.setText("Last updated: " + LocalDateTime.now().format(dtf));

        statsContainer.revalidate();
        statsContainer.repaint();
    }

    /**
     * Helper to create a styled statistic card.
     */
    private JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        // Subtle line border with a colored top border (simulated with CompoundBorder)
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor) // Top colored strip
        ));

        // Center Value (Large and Bold)
        JLabel valLabel = new JLabel(value, JLabel.CENTER);
        valLabel.setFont(new Font("Arial", Font.BOLD, 42));
        valLabel.setForeground(COLOR_CARD_TEXT);
        valLabel.setBorder(new EmptyBorder(10, 0, 0, 0));

        // Bottom Title (Light and Professional)
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        card.add(valLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        
        return card;
    }
}