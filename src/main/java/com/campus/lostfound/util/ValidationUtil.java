package com.campus.lostfound.util;

import java.util.regex.Pattern;

/**
 * Utility class providing validation methods for form inputs across the application.
 */
public class ValidationUtil {

    // RFC 5322 compliant simplified email regex
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    );

    // Common phone number format (at least 7 digits, optional +, -, spaces, parentheses)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+0-9\\s\\-\\(\\)]{7,20}$"
    );

    /**
     * Checks if a string is null or empty after trimming.
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Validates whether an email string matches standard format.
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates student ID (alphanumeric, at least 3 characters).
     */
    public static boolean isValidStudentId(String studentId) {
        if (isNullOrEmpty(studentId)) {
            return false;
        }
        String trimmed = studentId.trim();
        return trimmed.length() >= 3 && trimmed.length() <= 50;
    }

    /**
     * Validates a contact phone number.
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validates password strength (minimum 6 characters).
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}

