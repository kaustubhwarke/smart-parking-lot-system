package com.smartparking.service;

import com.smartparking.dto.request.CheckInRequest;
import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.enums.SpotType;

import java.util.List;

public interface ParkingService {

    ParkingTicketResponse checkIn(CheckInRequest request);

    ParkingTicketResponse checkOut(String ticketId);

    ParkingTicketResponse getTicket(String ticketId);

    List<ParkingTicketResponse> getActiveTickets();

    List<ParkingSpotResponse> getAllSpots(SpotType spotType, Boolean available);
}

