package com.hcl.assignment9.after;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/**
 * AFTER refactoring — orchestrates registration using constructor injection.
 * Depends on abstractions (UserRepository, EmailSender) instead of concrete classes.
 */
public class UserRegistrationService {

    private final UserValidator validator;
    private final UserRepository userRepository;
    private final EmailSender emailSender;

    public UserRegistrationService(
            UserValidator validator,
            UserRepository userRepository,
            EmailSender emailSender) {
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.emailSender = Objects.requireNonNull(emailSender, "emailSender must not be null");
    }

    public User register(String name, String email, String rawPassword) {
        validator.validate(name, email, rawPassword);

        String trimmedName = name.trim();
        String normalizedEmail = email.trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Email already registered: " + normalizedEmail);
        }

        User user = new User(trimmedName, normalizedEmail, hashPassword(rawPassword));
        User saved = userRepository.save(user);

        emailSender.send(
                saved.email(),
                "Welcome to HCL Student Portal",
                "Hello " + saved.name() + ", your account has been created."
        );
        return saved;
    }

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed).substring(0, 16);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
