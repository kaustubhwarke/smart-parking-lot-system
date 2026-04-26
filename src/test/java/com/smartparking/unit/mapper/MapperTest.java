package com.smartparking.unit.mapper;

import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.dto.response.VehicleResponse;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.*;
import com.smartparking.mapper.ParkingSpotMapper;
import com.smartparking.mapper.ParkingTicketMapper;
import com.smartparking.mapper.VehicleMapper;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Mapper Unit Tests")
class MapperTest {

    private final VehicleMapper vehicleMapper = new VehicleMapper();
    private final ParkingSpotMapper spotMapper = new ParkingSpotMapper();
    private final ParkingTicketMapper ticketMapper = new ParkingTicketMapper();

    // ── VehicleMapper ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("VehicleMapper.toResponse should map all entity fields to DTO")
    void vehicleMapper_toResponse_shouldMapAllFields() {
        // Arrange
        Vehicle v = TestDataFactory.aVehicle();
        // Act
        VehicleResponse resp = vehicleMapper.toResponse(v);
        // Assert
        assertThat(resp.getId()).isEqualTo(v.getId());
        assertThat(resp.getLicensePlate()).isEqualTo(v.getLicensePlate());
        assertThat(resp.getOwnerName()).isEqualTo(v.getOwnerName());
        assertThat(resp.getVehicleType()).isEqualTo(v.getVehicleType());
        assertThat(resp.getCreatedAt()).isEqualTo(v.getCreatedAt());
    }

    // ── ParkingSpotMapper ─────────────────────────────────────────────────────

    @Test
    @DisplayName("ParkingSpotMapper.toResponse should map all entity fields to DTO")
    void spotMapper_toResponse_shouldMapAllFields() {
        // Arrange
        ParkingSpot spot = TestDataFactory.aSpot();
        // Act
        ParkingSpotResponse resp = spotMapper.toResponse(spot);
        // Assert
        assertThat(resp.getId()).isEqualTo(spot.getId());
        assertThat(resp.getSpotNumber()).isEqualTo(spot.getSpotNumber());
        assertThat(resp.getFloorNumber()).isEqualTo(spot.getFloorNumber());
        assertThat(resp.getSpotType()).isEqualTo(spot.getSpotType());
        assertThat(resp.getSpotStatus()).isEqualTo(spot.getSpotStatus());
    }

    // ── ParkingTicketMapper ───────────────────────────────────────────────────

    @Test
    @DisplayName("ParkingTicketMapper.toResponse should map all fields for an active ticket")
    void ticketMapper_toResponse_activeTicket_shouldMapAllFields() {
        // Arrange
        ParkingTicket ticket = TestDataFactory.anActiveTicket();
        // Act
        ParkingTicketResponse resp = ticketMapper.toResponse(ticket);
        // Assert
        assertThat(resp.getTicketId()).isEqualTo(ticket.getId());
        assertThat(resp.getLicensePlate()).isEqualTo(ticket.getVehicle().getLicensePlate());
        assertThat(resp.getOwnerName()).isEqualTo(ticket.getVehicle().getOwnerName());
        assertThat(resp.getVehicleType()).isEqualTo(ticket.getVehicle().getVehicleType());
        assertThat(resp.getSpotNumber()).isEqualTo(ticket.getParkingSpot().getSpotNumber());
        assertThat(resp.getFloorNumber()).isEqualTo(ticket.getParkingSpot().getFloorNumber());
        assertThat(resp.getTicketStatus()).isEqualTo(TicketStatus.ACTIVE);
        assertThat(resp.getFee()).isNull();
        assertThat(resp.getExitTime()).isNull();
    }

    @Test
    @DisplayName("ParkingTicketMapper.toResponse should include fee and exitTime for a closed ticket")
    void ticketMapper_toResponse_closedTicket_shouldIncludeFeeAndExitTime() {
        // Arrange
        ParkingTicket ticket = TestDataFactory.aClosedTicket();
        // Act
        ParkingTicketResponse resp = ticketMapper.toResponse(ticket);
        // Assert
        assertThat(resp.getTicketStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThat(resp.getFee()).isEqualByComparingTo(new BigDecimal("2.00"));
        assertThat(resp.getExitTime()).isNotNull();
    }
}

