package com.smartparking.exception;

import org.springframework.http.HttpStatus;

/**
 * Base exception for all Smart Parking domain exceptions.
 * Carries an HTTP status code for the GlobalExceptionHandler to use.
 */
public class SmartParkingException extends RuntimeException {

    private final HttpStatus httpStatus;

    public SmartParkingException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}

