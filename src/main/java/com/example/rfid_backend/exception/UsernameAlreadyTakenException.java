package com.example.rfid_backend.exception;
public class UsernameAlreadyTakenException extends RuntimeException {
    public UsernameAlreadyTakenException(String username) {
        super(ErrorMessage.USERNAME_ALREADY_TAKEN.format(username));
    }
}