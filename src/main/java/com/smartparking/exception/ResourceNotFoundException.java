package com.smartparking.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends SmartParkingException {

    public ResourceNotFoundException(String resourceName, String identifier) {
        super(resourceName + " not found with identifier: " + identifier, HttpStatus.NOT_FOUND);
    }
}

