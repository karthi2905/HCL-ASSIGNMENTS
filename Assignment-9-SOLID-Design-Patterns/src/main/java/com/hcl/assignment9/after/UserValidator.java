package com.hcl.assignment9.after;

import java.util.regex.Pattern;

/**
 * Single Responsibility: validates registration input only.
 * Changing password policy or email rules affects only this class.
 */
public class UserValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    public void validate(String name, String email, String password) {
        if (name == null || name.isBlank() || name.trim().length() < 2) {
            throw new IllegalArgumentException("Name must be at least 2 characters.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
    }
}
