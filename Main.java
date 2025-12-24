package com.hms;

import com.hms.controller.SystemController;
import com.hms.view.LoginDialog;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Ensure GUI runs on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Initialize core controller (loads data & singletons)
            SystemController controller = new SystemController();
            
            // Launch entry point
            new LoginDialog(controller);
        });
    }
}