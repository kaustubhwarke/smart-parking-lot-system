package com.smartparking.mapper;

import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.entity.ParkingSpot;
import org.springframework.stereotype.Component;

@Component
public class ParkingSpotMapper {

    public ParkingSpotResponse toResponse(ParkingSpot spot) {
        return ParkingSpotResponse.builder()
                .id(spot.getId())
                .spotNumber(spot.getSpotNumber())
                .floorNumber(spot.getFloorNumber())
                .spotType(spot.getSpotType())
                .spotStatus(spot.getSpotStatus())
                .build();
    }
}

