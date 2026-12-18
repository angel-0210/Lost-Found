package com.campus.lostfound.ui;

import com.campus.lostfound.service.AuthService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Registration window for new university students.
 */
public class RegisterFrame extends JFrame {

    private final LoginFrame loginFrame;

    private final JTextField fullNameField;
    private final JTextField studentIdField;
    private final JTextField emailField;
    private final JTextField phoneField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JLabel errorLabel;

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;

        setTitle("Campus Lost & Found - Student Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // When closed, restore login frame
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (loginFrame != null) {
                    loginFrame.setVisible(true);
                }
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BACKGROUND);

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titleLabel = new JLabel("STUDENT REGISTRATION", SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Create an official campus account to report & recover belongings", SwingConstants.CENTER);
        subtitleLabel.setFont(UITheme.FONT_SMALL);
        subtitleLabel.setForeground(new Color(226, 232, 240));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(Box.createVerticalStrut(4), BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Card Panel
        JPanel cardPanel = UITheme.createCardPanel();
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 12, 4, 12);
        gbc.weightx = 1.0;

        int row = 0;

        // Full Name
        cardPanel.add(createFieldLabel("Full Name (e.g. John Doe)"), setGbc(gbc, row++));
        fullNameField = createStyledTextField();
        cardPanel.add(fullNameField, setGbc(gbc, row++));

        // Student ID
        cardPanel.add(createFieldLabel("Student ID (e.g. STU10293)"), setGbc(gbc, row++));
        studentIdField = createStyledTextField();
        cardPanel.add(studentIdField, setGbc(gbc, row++));

        // Email Address
        cardPanel.add(createFieldLabel("University Email (e.g. jdoe@university.edu)"), setGbc(gbc, row++));
        emailField = createStyledTextField();
        cardPanel.add(emailField, setGbc(gbc, row++));

        // Phone Number
        cardPanel.add(createFieldLabel("Phone Number (e.g. 555-019-2831)"), setGbc(gbc, row++));
        phoneField = createStyledTextField();
        cardPanel.add(phoneField, setGbc(gbc, row++));

        // Password
        cardPanel.add(createFieldLabel("Password (minimum 6 characters)"), setGbc(gbc, row++));
        passwordField = createStyledPasswordField();
        cardPanel.add(passwordField, setGbc(gbc, row++));

        // Confirm Password
        cardPanel.add(createFieldLabel("Confirm Password"), setGbc(gbc, row++));
        confirmPasswordField = createStyledPasswordField();
        cardPanel.add(confirmPasswordField, setGbc(gbc, row++));

        // Error message label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cardPanel.add(errorLabel, setGbc(gbc, row++));

        // Register Button
        JButton registerBtn = UITheme.createPrimaryButton("Create Account");
        registerBtn.setPreferredSize(new Dimension(240, 38));
        registerBtn.setMinimumSize(new Dimension(160, 38));
        cardPanel.add(registerBtn, setGbc(gbc, row++));

        // Back to Login Button
        JButton backBtn = UITheme.createSecondaryButton("Back to Login");
        backBtn.setPreferredSize(new Dimension(240, 34));
        backBtn.setMinimumSize(new Dimension(160, 34));
        cardPanel.add(backBtn, setGbc(gbc, row++));

        // Wrap Card Panel
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(16, 24, 20, 24));
        wrapper.add(cardPanel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(wrapper, BorderLayout.CENTER);

        setContentPane(mainPanel);

        // Actions
        registerBtn.addActionListener(e -> handleRegistration());
        backBtn.addActionListener(e -> returnToLogin());
    }

    private GridBagConstraints setGbc(GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        return gbc;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        return lbl;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField(20);
        tf.setFont(UITheme.FONT_BODY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return tf;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField(20);
        pf.setFont(UITheme.FONT_BODY);
        pf.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return pf;
    }

    private void handleRegistration() {
        errorLabel.setText(" ");

        String fullName = fullNameField.getText();
        String studentId = studentIdField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        try {
            AuthService.getInstance().register(
                    fullName,
                    studentId,
                    email,
                    phone,
                    password,
                    confirmPassword
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Account registered successfully!\nYou can now sign in using your Student ID or Email.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            returnToLogin();

        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database registration error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void returnToLogin() {
        this.dispose();
        if (loginFrame != null) {
            loginFrame.setVisible(true);
        }
    }
}

