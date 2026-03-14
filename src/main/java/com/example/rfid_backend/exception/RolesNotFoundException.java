package com.example.rfid_backend.exception;

public class RolesNotFoundException extends RuntimeException {
    public RolesNotFoundException() {
        super(ErrorMessage.ROLES_NOT_FOUND.format());
    }
}