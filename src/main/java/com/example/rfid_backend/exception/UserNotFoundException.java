package com.example.rfid_backend.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Integer userId) {
        super(ErrorMessage.USER_NOT_FOUND.format(userId));
    }
}