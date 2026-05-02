package com.smartparking.exception;

import org.springframework.http.HttpStatus;

public class InvalidOperationException extends SmartParkingException {

    public InvalidOperationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}

