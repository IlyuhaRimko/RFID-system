package com.example.rfid_backend.exception;

public class RfidKeyNotFoundException extends RuntimeException {
    public RfidKeyNotFoundException(Integer rfidKeyId) {
        super(ErrorMessage.RFID_KEY_NOT_FOUND.format(rfidKeyId));
    }
}