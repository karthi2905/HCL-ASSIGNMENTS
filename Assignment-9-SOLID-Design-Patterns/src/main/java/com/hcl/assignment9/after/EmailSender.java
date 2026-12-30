package com.hcl.assignment9.after;

/**
 * Abstraction for outbound email delivery (DIP).
 */
public interface EmailSender {
    void send(String toEmail, String subject, String body);
}
