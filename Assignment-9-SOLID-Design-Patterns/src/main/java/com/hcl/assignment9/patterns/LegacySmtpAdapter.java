package com.hcl.assignment9.patterns;

import com.hcl.assignment9.after.EmailSender;

import java.util.Objects;

/**
 * ADAPTER PATTERN use case:
 * Adapts the incompatible LegacySmtpClient API to our domain EmailSender interface
 * so UserRegistrationService works with it without modifying either class.
 */
public class LegacySmtpAdapter implements EmailSender {

    private final LegacySmtpClient legacyClient;

    public LegacySmtpAdapter(LegacySmtpClient legacyClient) {
        this.legacyClient = Objects.requireNonNull(legacyClient, "legacyClient must not be null");
    }

    @Override
    public void send(String toEmail, String subject, String body) {
        legacyClient.transmit(toEmail, subject, body);
    }
}
