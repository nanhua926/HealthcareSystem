package com.hms.view;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class AuditLogPanel extends JPanel {
    private JTextArea logArea;

    public AuditLogPanel() {
        setLayout(new BorderLayout());

        JLabel header = new JLabel(" System Security & Audit Logs", JLabel.LEFT);
        header.setFont(new Font("Monospaced", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(header, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(245, 245, 245));
        
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Reload Logs");
        refreshBtn.addActionListener(e -> loadLogs());
        add(refreshBtn, BorderLayout.SOUTH);

        loadLogs();
    }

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
                logArea.setText(sb.toString());
            } else {
                logArea.setText("No audit logs found.");
            }
        } catch (Exception e) {
            logArea.setText("Error reading logs: " + e.getMessage());
        }
    }
}