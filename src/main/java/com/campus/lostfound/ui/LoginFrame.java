package com.campus.lostfound.ui;

import com.campus.lostfound.config.DatabaseConnection;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Authentication window providing Student & Administrator sign-in.
 */
public class LoginFrame extends JFrame {

    private final JTextField identifierField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginFrame() {
        setTitle("Campus Lost & Found Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BACKGROUND);

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel titleLabel = new JLabel("CAMPUS LOST & FOUND", SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Centralized University Property Recovery Platform", SwingConstants.CENTER);
        subtitleLabel.setFont(UITheme.FONT_SMALL);
        subtitleLabel.setForeground(new Color(226, 232, 240));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(Box.createVerticalStrut(6), BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Form Card Panel
        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 12, 6, 12);
        gbc.weightx = 1.0;

        int row = 0;

        JLabel formTitle = new JLabel("Sign In to Your Account");
        formTitle.setFont(UITheme.FONT_SUBTITLE);
        formTitle.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = row++;
        cardPanel.add(formTitle, gbc);

        JLabel instructionLabel = new JLabel("Students and Administrators: enter your credentials below.");
        instructionLabel.setFont(UITheme.FONT_SMALL);
        instructionLabel.setForeground(UITheme.TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = row++;
        cardPanel.add(instructionLabel, gbc);

        gbc.gridy = row++;
        cardPanel.add(Box.createVerticalStrut(10), gbc);

        // Identifier (Email or Student ID)
        JLabel idLabel = new JLabel("Student ID or Email Address");
        idLabel.setFont(UITheme.FONT_BODY_BOLD);
        idLabel.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = row++;
        cardPanel.add(idLabel, gbc);

        identifierField = new JTextField(20);
        identifierField.setFont(UITheme.FONT_BODY);
        identifierField.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        gbc.gridy = row++;
        cardPanel.add(identifierField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UITheme.FONT_BODY_BOLD);
        passLabel.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = row++;
        cardPanel.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(UITheme.FONT_BODY);
        passwordField.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        gbc.gridy = row++;
        cardPanel.add(passwordField, gbc);

        gbc.gridy = row++;
        cardPanel.add(Box.createVerticalStrut(8), gbc);

        // Status / Error message
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        cardPanel.add(statusLabel, gbc);

        // Login Button
        JButton loginBtn = UITheme.createPrimaryButton("Login");
        loginBtn.setPreferredSize(new Dimension(240, 38));
        loginBtn.setMinimumSize(new Dimension(160, 38));
        gbc.gridy = row++;
        cardPanel.add(loginBtn, gbc);

        // Register Button
        JButton registerBtn = UITheme.createSecondaryButton("Register New Student Account");
        registerBtn.setPreferredSize(new Dimension(240, 36));
        registerBtn.setMinimumSize(new Dimension(160, 36));
        gbc.gridy = row++;
        cardPanel.add(registerBtn, gbc);

        // Assemble Content
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(20, 24, 24, 24));
        wrapper.add(cardPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(wrapper, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Event Listeners
        loginBtn.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());
        identifierField.addActionListener(e -> handleLogin());

        registerBtn.addActionListener(e -> {
            RegisterFrame regFrame = new RegisterFrame(this);
            regFrame.setVisible(true);
            this.setVisible(false);
        });

        // Test database connectivity in the background
        SwingUtilities.invokeLater(this::checkDatabaseHealth);
    }

    private void checkDatabaseHealth() {
        if (!DatabaseConnection.testConnection()) {
            statusLabel.setText("Database is offline. Please check MySQL service.");
        }
    }

    private void handleLogin() {
        String identifier = identifierField.getText().trim();
        String password = new String(passwordField.getPassword());

        statusLabel.setText(" ");

        if (identifier.isEmpty()) {
            statusLabel.setText("Please enter your Student ID or Email.");
            identifierField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            statusLabel.setText("Please enter your password.");
            passwordField.requestFocus();
            return;
        }

        try {
            User user = AuthService.getInstance().login(identifier, password);
            if (user != null) {
                // Launch Main Application Window
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(user);
                    mainFrame.setVisible(true);
                    this.dispose();
                });
            }
        } catch (IllegalArgumentException ex) {
            statusLabel.setText(ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocus();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

