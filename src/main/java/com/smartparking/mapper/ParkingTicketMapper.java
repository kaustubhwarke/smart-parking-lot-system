package com.smartparking.mapper;

import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.entity.ParkingTicket;
import org.springframework.stereotype.Component;

@Component
public class ParkingTicketMapper {

    public ParkingTicketResponse toResponse(ParkingTicket ticket) {
        return ParkingTicketResponse.builder()
                .ticketId(ticket.getId())
                .vehicleId(ticket.getVehicle().getId())
                .licensePlate(ticket.getVehicle().getLicensePlate())
                .ownerName(ticket.getVehicle().getOwnerName())
                .vehicleType(ticket.getVehicle().getVehicleType())
                .spotNumber(ticket.getParkingSpot().getSpotNumber())
                .floorNumber(ticket.getParkingSpot().getFloorNumber())
                .entryTime(ticket.getEntryTime())
                .exitTime(ticket.getExitTime())
                .fee(ticket.getFee())
                .ticketStatus(ticket.getTicketStatus())
                .build();
    }
}

