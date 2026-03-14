package com.example.rfid_backend.exception;

public class UserNotActiveException extends RuntimeException {
    public UserNotActiveException() {
        super(ErrorMessage.USER_INACTIVE.format());
    }
}
