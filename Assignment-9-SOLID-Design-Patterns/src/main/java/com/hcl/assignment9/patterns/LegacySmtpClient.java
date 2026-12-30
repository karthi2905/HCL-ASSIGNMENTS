package com.hcl.assignment9.patterns;

/**
 * Simulated third-party legacy mailer with an incompatible method signature.
 */
public class LegacySmtpClient {
    public void transmit(String recipientAddress, String header, String payload) {
        System.out.println("[ADAPTER][LEGACY SMTP] recipient=" + recipientAddress
                + " | header=" + header + " | payload=" + payload);
    }
}
