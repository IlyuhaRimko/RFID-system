package com.example.rfid_backend.exception;

public class DefaultRoleNotFoundException extends RuntimeException {
    public DefaultRoleNotFoundException(String roleName) {
        super(ErrorMessage.DEFAULT_ROLE_NOT_FOUND.format(roleName));
    }
}