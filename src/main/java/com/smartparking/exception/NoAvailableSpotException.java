package com.smartparking.exception;

import org.springframework.http.HttpStatus;

public class NoAvailableSpotException extends SmartParkingException {

    public NoAvailableSpotException(String vehicleType) {
        super("No available parking spot found for vehicle type: " + vehicleType, HttpStatus.CONFLICT);
    }
}

