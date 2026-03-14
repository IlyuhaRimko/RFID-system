package com.example.rfid_backend.exception;

public class ContactNotFoundException extends RuntimeException {

    public ContactNotFoundException(Integer contactId) {
        super(ErrorMessage.CONTACT_NOT_FOUND.format(contactId));
    }
}