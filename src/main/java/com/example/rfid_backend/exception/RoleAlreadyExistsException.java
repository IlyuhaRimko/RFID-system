package com.example.rfid_backend.exception;

public class RoleAlreadyExistsException extends RuntimeException {
    public RoleAlreadyExistsException(String roleName) {
        super(ErrorMessage.ROLE_ALREADY_EXISTS.format(roleName));
    }
}