package com.example.rfid_backend.exception;

public class RfidUidAlreadyExistsException extends RuntimeException {
    public RfidUidAlreadyExistsException(String rfidUid) {
        super(ErrorMessage.RFID_UID_EXISTS.format(rfidUid));
    }

    public RfidUidAlreadyExistsException(String rfidUid, String messageKey) {
        super(ErrorMessage.valueOf(messageKey).format(rfidUid));
    }
}