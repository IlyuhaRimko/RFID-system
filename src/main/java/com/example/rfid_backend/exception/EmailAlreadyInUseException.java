package com.example.rfid_backend.exception;

public class EmailAlreadyInUseException extends RuntimeException {
    public EmailAlreadyInUseException(String email) {
        super(ErrorMessage.EMAIL_ALREADY_IN_USE.format(email));
    }
}