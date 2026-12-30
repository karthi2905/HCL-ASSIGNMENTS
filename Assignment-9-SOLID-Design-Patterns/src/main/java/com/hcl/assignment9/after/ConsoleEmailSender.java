package com.hcl.assignment9.after;

/**
 * Single Responsibility: delivers emails (console simulation of SMTP/provider).
 */
public class ConsoleEmailSender implements EmailSender {

    @Override
    public void send(String toEmail, String subject, String body) {
        System.out.println("[AFTER][EMAIL] To: " + toEmail
                + " | Subject: " + subject + " | Body: " + body);
    }
}
