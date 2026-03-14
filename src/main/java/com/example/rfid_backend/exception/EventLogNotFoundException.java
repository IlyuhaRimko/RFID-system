package com.example.rfid_backend.exception;

public class EventLogNotFoundException extends RuntimeException {
    public EventLogNotFoundException(Integer eventLogId) {
        super(ErrorMessage.EVENT_LOG_NOT_FOUND.format(eventLogId));
    }
}