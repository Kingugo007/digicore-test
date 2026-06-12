package com.digicore.eventbooking.exception;

// Used for business rule violations that aren't really bad input,
// e.g. trying to book a full or closed event, or booking twice with the same email.
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
