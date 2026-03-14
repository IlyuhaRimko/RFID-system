package com.example.rfid_backend.exception;

public class TokenExpiredException extends RuntimeException {
    public TokenExpiredException() {
        super(ErrorMessage.TOKEN_EXPIRED.format());
    }
}
