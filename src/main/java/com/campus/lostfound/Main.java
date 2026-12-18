package com.campus.lostfound;

import com.campus.lostfound.config.DatabaseConnection;
import com.campus.lostfound.ui.LoginFrame;
import com.campus.lostfound.ui.UITheme;

import javax.swing.*;

/**
 * Main application launcher for the Campus Lost & Found Management System.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Configure system aesthetics and fonts
        UITheme.setupLookAndFeel();

        // 2. Initialize and test database connectivity
        SwingUtilities.invokeLater(() -> {
            boolean connected = DatabaseConnection.testConnection();

            if (!connected) {
                JOptionPane.showMessageDialog(
                        null,
                        "Warning: Could not connect to MySQL Server.\n\n" +
                        "Please verify:\n" +
                        "1. MySQL Server service is running (MySQL80).\n" +
                        "2. Database 'campus_lost_found' exists (run 'database/schema.sql').\n" +
                        "3. Credentials in 'src/main/resources/db.properties' are correct.\n\n" +
                        "The application will open, but database operations will require MySQL.",
                        "Database Connection Notice",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            // 3. Launch Login Window
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

