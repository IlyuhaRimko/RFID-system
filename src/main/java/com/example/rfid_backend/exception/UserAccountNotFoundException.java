package com.example.rfid_backend.exception;
public class UserAccountNotFoundException extends RuntimeException {
    public UserAccountNotFoundException(Integer userId) {
        super(ErrorMessage.ACCOUNT_NOT_FOUND_BY_USER_ID.format(userId));
    }
}