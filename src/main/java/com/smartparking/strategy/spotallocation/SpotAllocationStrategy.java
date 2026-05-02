package com.smartparking.strategy.spotallocation;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.VehicleType;

import java.util.Optional;

/**
 * Strategy interface for parking spot allocation.
 * Implementations decide which available spot to assign to an incoming vehicle.
 */
public interface SpotAllocationStrategy {

    /**
     * Allocates the best available parking spot for the given vehicle type.
     *
     * @param vehicleType the type of vehicle requesting a spot
     * @return an Optional containing the allocated spot, or empty if none available
     */
    Optional<ParkingSpot> allocate(VehicleType vehicleType);
}

