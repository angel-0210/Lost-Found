package com.campus.lostfound.service;

import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.PasswordUtil;
import com.campus.lostfound.util.ValidationUtil;

import java.sql.SQLException;

/**
 * Service managing user authentication, registration, session state, and profile updates.
 */
public class AuthService {

    private static AuthService instance;
    private final UserDAO userDAO;
    private User currentUser;

    private AuthService() {
        this.userDAO = new UserDAO();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    /**
     * Authenticates a user using either Email or Student ID.
     *
     * @param identifier email or student ID
     * @param password plain text password
     * @return the logged-in User
     * @throws IllegalArgumentException on invalid credentials
     * @throws SQLException on database errors
     */
    public User login(String identifier, String password) throws SQLException {
        if (ValidationUtil.isNullOrEmpty(identifier) || ValidationUtil.isNullOrEmpty(password)) {
            throw new IllegalArgumentException("Student ID/Email and password must not be empty.");
        }

        User user = userDAO.getUserByEmailOrStudentId(identifier.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid login credentials. User not found.");
        }

        boolean valid = PasswordUtil.checkPassword(password, user.getPasswordHash());
        if (!valid) {
            throw new IllegalArgumentException("Invalid password. Please check your credentials.");
        }

        this.currentUser = user;
        return user;
    }

    /**
     * Registers a new student account with the default 'STUDENT' role.
     */
    public User register(String fullName, String studentId, String email, String phone,
                         String password, String confirmPassword) throws SQLException {

        // 1. Mandatory field checks
        if (ValidationUtil.isNullOrEmpty(fullName)) {
            throw new IllegalArgumentException("Full Name is required.");
        }
        if (!ValidationUtil.isValidStudentId(studentId)) {
            throw new IllegalArgumentException("Valid Student ID is required (3 to 50 characters).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid university email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match. Please re-enter.");
        }

        // 2. Uniqueness checks
        if (userDAO.isEmailTaken(email.trim(), 0)) {
            throw new IllegalArgumentException("The email address '" + email.trim() + "' is already registered.");
        }
        if (userDAO.isStudentIdTaken(studentId.trim(), 0)) {
            throw new IllegalArgumentException("The Student ID '" + studentId.trim() + "' is already registered.");
        }

        // 3. Hash password and persist
        String hash = PasswordUtil.hashPassword(password);
        User newUser = new User(
                fullName.trim(),
                studentId.trim().toUpperCase(),
                email.trim().toLowerCase(),
                phone.trim(),
                hash,
                "STUDENT"
        );

        int generatedId = userDAO.createUser(newUser);
        newUser.setUserId(generatedId);
        return newUser;
    }

    /**
     * Updates profile details of the current logged-in user.
     */
    public void updateProfile(String fullName, String phone, String currentPassword,
                              String newPassword, String confirmNewPassword) throws SQLException {

        if (currentUser == null) {
            throw new IllegalStateException("No user is currently logged in.");
        }

        if (ValidationUtil.isNullOrEmpty(fullName)) {
            throw new IllegalArgumentException("Full Name cannot be empty.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please provide a valid phone number.");
        }

        currentUser.setFullName(fullName.trim());
        currentUser.setPhone(phone.trim());
        userDAO.updateUser(currentUser);

        // If the user entered a new password
        if (!ValidationUtil.isNullOrEmpty(newPassword)) {
            if (ValidationUtil.isNullOrEmpty(currentPassword)) {
                throw new IllegalArgumentException("Current password is required to set a new password.");
            }
            if (!PasswordUtil.checkPassword(currentPassword, currentUser.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect.");
            }
            if (!ValidationUtil.isValidPassword(newPassword)) {
                throw new IllegalArgumentException("New password must be at least 6 characters long.");
            }
            if (!newPassword.equals(confirmNewPassword)) {
                throw new IllegalArgumentException("New password and confirmation do not match.");
            }

            String newHash = PasswordUtil.hashPassword(newPassword);
            userDAO.updatePassword(currentUser.getUserId(), newHash);
            currentUser.setPasswordHash(newHash);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return this.currentUser != null;
    }

    public boolean isAdmin() {
        return this.currentUser != null && this.currentUser.isAdmin();
    }

    public void logout() {
        this.currentUser = null;
    }
}

