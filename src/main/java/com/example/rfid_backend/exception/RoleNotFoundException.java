package com.example.rfid_backend.exception;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(Integer roleId) {
        super(ErrorMessage.ROLE_NOT_FOUND.format(roleId));
    }
}