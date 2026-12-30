package com.hcl.assignment9.before;

import java.util.HashMap;
import java.util.Map;

/**
 * BEFORE refactoring — violates Single Responsibility Principle (SRP)
 * and Dependency Inversion Principle (DIP).
 *
 * This single class has THREE independent reasons to change:
 *  1. Validation rules change (name length, email format, password policy)
 *  2. Persistence mechanism changes (HashMap -> JDBC/JPA/PostgreSQL)
 *  3. Email transport or message template changes (console -> SMTP/SendGrid)
 */
public class UserRegistrationManager {

    private final Map<String, String> database = new HashMap<>();

    public String registerUser(String name, String email, String password) {
        // Responsibility 1: Input Validation
        if (name == null || name.isBlank() || name.trim().length() < 2) {
            throw new IllegalArgumentException("Name must be at least 2 characters.");
        }
        if (email == null || !email.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }

        // Responsibility 2: Database Access (tightly coupled to HashMap)
        String normalizedEmail = email.trim().toLowerCase();
        if (database.containsKey(normalizedEmail)) {
            throw new IllegalStateException("Email already registered: " + normalizedEmail);
        }
        String storedRecord = name.trim() + "|" + normalizedEmail + "|HASHED(" + password.length() + ")";
        database.put(normalizedEmail, storedRecord);
        System.out.println("[BEFORE][DB] Inserted row into users table: " + storedRecord);

        // Responsibility 3: Email Sending (hard-coded transport & template)
        System.out.println("[BEFORE][SMTP] To: " + normalizedEmail
                + " | Subject: Welcome! | Body: Hello " + name.trim() + ", account created.");

        return normalizedEmail;
    }

    public int countUsers() {
        return database.size();
    }
}
