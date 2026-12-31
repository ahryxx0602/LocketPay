package com.locketpay.identity.application.port.out;

public interface EmailSenderPort {
    void sendVerificationEmail(String toEmail, String displayName, String rawToken);
    void sendPasswordResetEmail(String toEmail, String displayName, String rawToken);
}
