package com.smartparking.controller;

import com.smartparking.dto.request.CheckInRequest;
import com.smartparking.dto.response.ApiResponse;
import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.enums.SpotType;
import com.smartparking.service.ParkingService;
import com.smartparking.util.TraceContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parking")
@Tag(name = "Parking", description = "APIs for vehicle check-in, check-out, ticket queries and spot availability")
public class ParkingController {

    private static final Logger log = LoggerFactory.getLogger(ParkingController.class);

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/checkin")
    @Operation(summary = "Vehicle Check-In",
            description = "Assigns the nearest available spot and creates an active parking ticket")
    public ResponseEntity<ApiResponse<ParkingTicketResponse>> checkIn(
            @Valid @RequestBody CheckInRequest request) {

        ParkingTicketResponse data = parkingService.checkIn(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<ParkingTicketResponse>builder()
                .success(true)
                .message("Vehicle checked in successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @PostMapping("/checkout/{ticketId}")
    @Operation(summary = "Vehicle Check-Out",
            description = "Closes the ticket, calculates fee and frees the parking spot")
    public ResponseEntity<ApiResponse<ParkingTicketResponse>> checkOut(
            @Parameter(description = "Parking ticket ID") @PathVariable String ticketId) {

        ParkingTicketResponse data = parkingService.checkOut(ticketId);
        return ResponseEntity.ok(ApiResponse.<ParkingTicketResponse>builder()
                .success(true)
                .message("Vehicle checked out successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @GetMapping("/ticket/{ticketId}")
    @Operation(summary = "Get Ticket", description = "Retrieve a parking ticket by ID")
    public ResponseEntity<ApiResponse<ParkingTicketResponse>> getTicket(
            @Parameter(description = "Parking ticket ID") @PathVariable String ticketId) {

        ParkingTicketResponse data = parkingService.getTicket(ticketId);
        return ResponseEntity.ok(ApiResponse.<ParkingTicketResponse>builder()
                .success(true)
                .message("Ticket retrieved successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @GetMapping("/tickets/active")
    @Operation(summary = "Get Active Tickets", description = "List all currently active (parked) tickets")
    public ResponseEntity<ApiResponse<List<ParkingTicketResponse>>> getActiveTickets() {

        List<ParkingTicketResponse> data = parkingService.getActiveTickets();
        return ResponseEntity.ok(ApiResponse.<List<ParkingTicketResponse>>builder()
                .success(true)
                .message("Active tickets retrieved successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @GetMapping("/spots")
    @Operation(summary = "Get Parking Spots",
            description = "List parking spots with optional filters: type (SMALL|MEDIUM|LARGE) and available (true|false)")
    public ResponseEntity<ApiResponse<List<ParkingSpotResponse>>> getSpots(
            @Parameter(description = "Filter by spot type") @RequestParam(required = false) SpotType type,
            @Parameter(description = "Filter by availability") @RequestParam(required = false) Boolean available) {

        List<ParkingSpotResponse> data = parkingService.getAllSpots(type, available);
        return ResponseEntity.ok(ApiResponse.<List<ParkingSpotResponse>>builder()
                .success(true)
                .message("Spots retrieved successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }
}

