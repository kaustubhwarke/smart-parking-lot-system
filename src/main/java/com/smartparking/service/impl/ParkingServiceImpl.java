package com.smartparking.service.impl;

import com.smartparking.dto.request.CheckInRequest;
import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import com.smartparking.enums.TicketStatus;
import com.smartparking.exception.InvalidOperationException;
import com.smartparking.exception.NoAvailableSpotException;
import com.smartparking.exception.ResourceNotFoundException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.mapper.ParkingSpotMapper;
import com.smartparking.mapper.ParkingTicketMapper;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.ParkingService;
import com.smartparking.strategy.fee.FeeCalculatorFactory;
import com.smartparking.strategy.spotallocation.SpotAllocationStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingServiceImpl implements ParkingService {

    private static final Logger log = LoggerFactory.getLogger(ParkingServiceImpl.class);

    private final VehicleRepository vehicleRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final ParkingTicketRepository parkingTicketRepository;
    private final SpotAllocationStrategy spotAllocationStrategy;
    private final FeeCalculatorFactory feeCalculatorFactory;
    private final ParkingTicketMapper parkingTicketMapper;
    private final ParkingSpotMapper parkingSpotMapper;

    public ParkingServiceImpl(VehicleRepository vehicleRepository,
            ParkingSpotRepository parkingSpotRepository,
            ParkingTicketRepository parkingTicketRepository,
            SpotAllocationStrategy spotAllocationStrategy,
            FeeCalculatorFactory feeCalculatorFactory,
            ParkingTicketMapper parkingTicketMapper,
            ParkingSpotMapper parkingSpotMapper) {
        this.vehicleRepository = vehicleRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.parkingTicketRepository = parkingTicketRepository;
        this.spotAllocationStrategy = spotAllocationStrategy;
        this.feeCalculatorFactory = feeCalculatorFactory;
        this.parkingTicketMapper = parkingTicketMapper;
        this.parkingSpotMapper = parkingSpotMapper;
    }

    // ── Check-In ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ParkingTicketResponse checkIn(CheckInRequest request) {
        String plate = request.getLicensePlate().toUpperCase().trim();
        log.info("Check-in: licensePlate={} vehicleType={}", plate, request.getVehicleType());

        // Prevent duplicate active sessions
        if (parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                plate, TicketStatus.ACTIVE)) {
            throw new VehicleAlreadyParkedException(plate);
        }

        // Find or auto-create vehicle record
        Vehicle vehicle = vehicleRepository.findByLicensePlate(plate)
                .orElseGet(() -> vehicleRepository.save(
                        Vehicle.builder()
                                .licensePlate(plate)
                                .ownerName(request.getOwnerName().trim())
                                .vehicleType(request.getVehicleType())
                                .build()
                ));

        // Allocate best available spot
        ParkingSpot spot = spotAllocationStrategy.allocate(request.getVehicleType())
                .orElseThrow(() -> new NoAvailableSpotException(request.getVehicleType().name()));

        // Mark spot OCCUPIED
        spot.setSpotStatus(SpotStatus.OCCUPIED);
        parkingSpotRepository.save(spot);

        // Create and persist ticket
        ParkingTicket ticket = parkingTicketRepository.save(
                ParkingTicket.builder()
                        .vehicle(vehicle)
                        .parkingSpot(spot)
                        .entryTime(LocalDateTime.now())
                        .ticketStatus(TicketStatus.ACTIVE)
                        .build()
        );

        log.info("Check-in successful: ticketId={} plate={} spot={} floor={}",
                ticket.getId(), plate, spot.getSpotNumber(), spot.getFloorNumber());
        return parkingTicketMapper.toResponse(ticket);
    }

    // ── Check-Out ────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ParkingTicketResponse checkOut(String ticketId) {
        log.info("Check-out: ticketId={}", ticketId);

        ParkingTicket ticket = parkingTicketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("ParkingTicket", ticketId));

        if (ticket.getTicketStatus() == TicketStatus.CLOSED) {
            throw new InvalidOperationException(
                    "Ticket " + ticketId + " is already closed. Vehicle has already checked out.");
        }

        LocalDateTime exitTime = LocalDateTime.now();
        var fee = feeCalculatorFactory
                .getStrategy(ticket.getVehicle().getVehicleType())
                .calculate(ticket.getEntryTime(), exitTime);

        // Close the ticket
        ticket.setExitTime(exitTime);
        ticket.setFee(fee);
        ticket.setTicketStatus(TicketStatus.CLOSED);
        parkingTicketRepository.save(ticket);

        // Free the parking spot
        ParkingSpot spot = ticket.getParkingSpot();
        spot.setSpotStatus(SpotStatus.AVAILABLE);
        parkingSpotRepository.save(spot);

        log.info("Check-out successful: ticketId={} plate={} fee={} duration=entry[{}]->exit[{}]",
                ticketId, ticket.getVehicle().getLicensePlate(), fee,
                ticket.getEntryTime(), exitTime);
        return parkingTicketMapper.toResponse(ticket);
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ParkingTicketResponse getTicket(String ticketId) {
        log.info("Fetching ticket: ticketId={}", ticketId);
        return parkingTicketMapper.toResponse(
                parkingTicketRepository.findById(ticketId)
                        .orElseThrow(() -> new ResourceNotFoundException("ParkingTicket", ticketId))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingTicketResponse> getActiveTickets() {
        log.info("Fetching all active tickets");
        return parkingTicketRepository.findByTicketStatus(TicketStatus.ACTIVE)
                .stream()
                .map(parkingTicketMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSpotResponse> getAllSpots(SpotType spotType, Boolean available) {
        log.info("Fetching spots: type={} available={}", spotType, available);

        if (spotType != null && available != null) {
            SpotStatus status = Boolean.TRUE.equals(available) ? SpotStatus.AVAILABLE : SpotStatus.OCCUPIED;
            return parkingSpotRepository
                    .findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(spotType, status)
                    .stream().map(parkingSpotMapper::toResponse).collect(Collectors.toList());
        }
        if (spotType != null) {
            return parkingSpotRepository
                    .findBySpotTypeOrderByFloorNumberAscSpotNumberAsc(spotType)
                    .stream().map(parkingSpotMapper::toResponse).collect(Collectors.toList());
        }
        if (available != null) {
            SpotStatus status = Boolean.TRUE.equals(available) ? SpotStatus.AVAILABLE : SpotStatus.OCCUPIED;
            return parkingSpotRepository
                    .findBySpotStatusOrderByFloorNumberAscSpotNumberAsc(status)
                    .stream().map(parkingSpotMapper::toResponse).collect(Collectors.toList());
        }
        return parkingSpotRepository.findAll()
                .stream().map(parkingSpotMapper::toResponse).collect(Collectors.toList());
    }
}

