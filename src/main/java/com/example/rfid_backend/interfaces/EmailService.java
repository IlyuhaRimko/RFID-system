package com.example.rfid_backend.interfaces;

public interface EmailService {
    void sendActivationEmail(String toEmail, String token);

    void sendPasswordResetEmail(String toEmail, String token);

    void sendWelcomeNewUserEmail(String toEmail, String username);
}