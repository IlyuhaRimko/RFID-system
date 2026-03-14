package com.example.rfid_backend.exception;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String tokenInfo) {
        super(ErrorMessage.INVALID_TOKEN.format(tokenInfo));
    }
}
