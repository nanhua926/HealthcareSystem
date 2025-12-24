package com.hms.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * AuditLogPanel - Provides a read-only view of system security logs.
 * Displays logs in reverse-chronological order for administrative review.
 */
public class AuditLogPanel extends JPanel {
    private JTextArea logArea;
    
    // Standard Theme Colors
    private final Color COLOR_PRIMARY = new Color(41, 128, 185);
    private final Color COLOR_BG = new Color(245, 247, 250);
    private final Color LOG_BG = new Color(250, 250, 250);
    private final Font FONT_TITLE = new Font("Arial", Font.BOLD, 18);
    private final Font FONT_LOG = new Font("Monospaced", Font.PLAIN, 12);

    public AuditLogPanel() {
        initializeUI();
        loadLogs();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("System Security & Audit Logs");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(new Color(44, 62, 80));
        
        JLabel subtitleLabel = new JLabel("Viewing recorded system activities (Newest first)");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        subtitleLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // --- Log Display Section ---
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(FONT_LOG);
        logArea.setBackground(LOG_BG);
        logArea.setForeground(new Color(33, 33, 33));
        
        // Add padding inside the text area so text doesn't touch the edges
        logArea.setMargin(new Insets(10, 15, 10, 15));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220), 1));
        // Ensure scrollbar is always visible or behaves nicely
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        add(scrollPane, BorderLayout.CENTER);

        // --- Footer Section (Buttons) ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 15));
        footerPanel.setOpaque(false);

        JButton refreshBtn = new JButton("Reload Audit Logs");
        refreshBtn.setPreferredSize(new Dimension(180, 40));
        refreshBtn.setBackground(COLOR_PRIMARY);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 13));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        refreshBtn.addActionListener(e -> loadLogs());
        
        footerPanel.add(refreshBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }

    /**
     * Reads the audit log file and populates the text area.
     * Reverses the order to show the latest entries at the top.
     */
    private void loadLogs() {
        try {
            java.nio.file.Path path = Paths.get("data/audit_log.txt");
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);
                StringBuilder sb = new StringBuilder();
                
                // Display newest logs first (reverse order)
                for (int i = lines.size() - 1; i >= 0; i--) {
                    sb.append(lines.get(i)).append("\n");
                }
                
                if (lines.isEmpty()) {
                    logArea.setText("--- Log file is empty ---");
                } else {
                    logArea.setText(sb.toString());
                    // Reset scroll position to top since newest logs are at the top
                    logArea.setCaretPosition(0);
                }
            } else {
                logArea.setText("Error: Audit log file not found at " + path.toAbsolutePath());
                logArea.setForeground(Color.RED);
            }
        } catch (Exception e) {
            logArea.setText("Critical Error reading logs: " + e.getMessage());
            logArea.setForeground(Color.RED);
        }
    }
}