package com.campus.lostfound.ui;

import com.campus.lostfound.model.User;
import com.campus.lostfound.service.AuthService;
import com.campus.lostfound.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Profile management panel allowing users to inspect account metadata,
 * update contact details, and change account passwords securely.
 */
public class ProfilePanel extends JPanel {

    private final MainFrame mainFrame;
    private final User currentUser;

    private JTextField fullNameField;
    private JTextField studentIdField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField roleField;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public ProfilePanel(MainFrame mainFrame, User currentUser) {
        this.mainFrame = mainFrame;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        initUI();
    }

    private void initUI() {
        // Top Header
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("User Profile Settings");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY_DARK);

        JLabel subtitleLabel = new JLabel("View and update personal profile details and update account security.");
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerCard.add(titleBox, BorderLayout.WEST);

        add(headerCard, BorderLayout.NORTH);

        // Center Card
        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 16, 6, 16);
        gbc.weightx = 1.0;

        int row = 0;

        // Account Details Section
        JLabel sec1 = new JLabel("Account Information");
        sec1.setFont(UITheme.FONT_SUBTITLE);
        sec1.setForeground(UITheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = row++;
        cardPanel.add(sec1, gbc);

        // Student ID (read-only)
        gbc.gridy = row++;
        cardPanel.add(new JLabel("Student / University ID:"), gbc);
        studentIdField = new JTextField(currentUser.getStudentId());
        studentIdField.setEditable(false);
        studentIdField.setBackground(new Color(241, 245, 249));
        studentIdField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(studentIdField, gbc);

        // Email (read-only)
        gbc.gridy = row++;
        cardPanel.add(new JLabel("University Email:"), gbc);
        emailField = new JTextField(currentUser.getEmail());
        emailField.setEditable(false);
        emailField.setBackground(new Color(241, 245, 249));
        emailField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(emailField, gbc);

        // Role (read-only)
        gbc.gridy = row++;
        cardPanel.add(new JLabel("Assigned System Role:"), gbc);
        roleField = new JTextField(currentUser.getRole());
        roleField.setEditable(false);
        roleField.setBackground(new Color(241, 245, 249));
        roleField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(roleField, gbc);

        // Full Name (Editable)
        gbc.gridy = row++;
        cardPanel.add(new JLabel("Full Name:"), gbc);
        fullNameField = new JTextField(currentUser.getFullName());
        fullNameField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(fullNameField, gbc);

        // Phone (Editable)
        gbc.gridy = row++;
        cardPanel.add(new JLabel("Phone Number:"), gbc);
        phoneField = new JTextField(currentUser.getPhone());
        phoneField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(phoneField, gbc);

        gbc.gridy = row++;
        cardPanel.add(Box.createVerticalStrut(10), gbc);

        // Password Change Section
        JLabel sec2 = new JLabel("Security & Password (Optional - leave blank to keep existing)");
        sec2.setFont(UITheme.FONT_SUBTITLE);
        sec2.setForeground(UITheme.PRIMARY);
        gbc.gridy = row++;
        cardPanel.add(sec2, gbc);

        gbc.gridy = row++;
        cardPanel.add(new JLabel("Current Password:"), gbc);
        currentPasswordField = new JPasswordField(20);
        currentPasswordField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(currentPasswordField, gbc);

        gbc.gridy = row++;
        cardPanel.add(new JLabel("New Password (min 6 characters):"), gbc);
        newPasswordField = new JPasswordField(20);
        newPasswordField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(newPasswordField, gbc);

        gbc.gridy = row++;
        cardPanel.add(new JLabel("Confirm New Password:"), gbc);
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setBorder(new CompoundBorder(new LineBorder(UITheme.BORDER_COLOR, 1), new EmptyBorder(6, 8, 6, 8)));
        gbc.gridy = row++;
        cardPanel.add(confirmPasswordField, gbc);

        gbc.gridy = row++;
        cardPanel.add(Box.createVerticalStrut(10), gbc);

        // Save Button
        JButton saveBtn = UITheme.createPrimaryButton("Save Profile Changes");
        saveBtn.addActionListener(e -> handleSaveProfile());
        gbc.gridy = row++;
        cardPanel.add(saveBtn, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(cardPanel, BorderLayout.NORTH);

        add(wrapper, BorderLayout.CENTER);
    }

    private void handleSaveProfile() {
        String newFullName = fullNameField.getText().trim();
        String newPhone = phoneField.getText().trim();
        String currPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confPass = new String(confirmPasswordField.getPassword());

        if (ValidationUtil.isNullOrEmpty(newFullName)) {
            JOptionPane.showMessageDialog(this, "Full Name cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidPhone(newPhone)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            AuthService.getInstance().updateProfile(newFullName, newPhone, currPass, newPass, confPass);
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");

            JOptionPane.showMessageDialog(
                    this,
                    "Profile updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            mainFrame.updateHeaderUser();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

