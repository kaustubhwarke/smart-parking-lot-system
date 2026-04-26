package com.smartparking.exception;

import org.springframework.http.HttpStatus;

public class VehicleAlreadyParkedException extends SmartParkingException {

    public VehicleAlreadyParkedException(String licensePlate) {
        super("Vehicle with license plate '" + licensePlate + "' is already parked. Please check out first.", HttpStatus.CONFLICT);
    }
}

