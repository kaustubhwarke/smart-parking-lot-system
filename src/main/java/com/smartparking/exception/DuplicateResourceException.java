package com.smartparking.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends SmartParkingException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}

