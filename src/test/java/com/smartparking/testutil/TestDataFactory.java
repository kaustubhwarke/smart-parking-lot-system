package com.smartparking.testutil;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.User;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Centralized factory for test data to eliminate duplication across test classes.
 */
public final class TestDataFactory {

    public static final String VEHICLE_ID = "vehicle-uuid-001";
    public static final String SPOT_ID = "spot-uuid-001";
    public static final String TICKET_ID = "ticket-uuid-001";
    public static final String USER_ID = "user-uuid-001";
    public static final String LICENSE_PLATE = "MH12AB1234";
    public static final String OWNER_NAME = "Test Owner";
    public static final String SPOT_NUMBER = "F1-M01";
    public static final int FLOOR_NUMBER = 1;

    private TestDataFactory() {
    }

    // ── Entities ──────────────────────────────────────────────────────────────

    public static Vehicle aVehicle() {
        Vehicle v = new Vehicle();
        v.setId(VEHICLE_ID);
        v.setLicensePlate(LICENSE_PLATE);
        v.setOwnerName(OWNER_NAME);
        v.setVehicleType(VehicleType.CAR);
        v.setCreatedAt(LocalDateTime.now());
        return v;
    }

    public static Vehicle aVehicle(String plate, VehicleType type) {
        Vehicle v = new Vehicle();
        v.setId(VEHICLE_ID);
        v.setLicensePlate(plate);
        v.setOwnerName(OWNER_NAME);
        v.setVehicleType(type);
        v.setCreatedAt(LocalDateTime.now());
        return v;
    }

    public static ParkingSpot aSpot() {
        ParkingSpot s = new ParkingSpot();
        s.setId(SPOT_ID);
        s.setSpotNumber(SPOT_NUMBER);
        s.setFloorNumber(FLOOR_NUMBER);
        s.setSpotType(SpotType.MEDIUM);
        s.setSpotStatus(SpotStatus.AVAILABLE);
        return s;
    }

    public static ParkingSpot aSpot(SpotType type, SpotStatus status) {
        ParkingSpot s = new ParkingSpot();
        s.setId(SPOT_ID);
        s.setSpotNumber("F1-S01");
        s.setFloorNumber(1);
        s.setSpotType(type);
        s.setSpotStatus(status);
        return s;
    }

    public static ParkingTicket anActiveTicket() {
        ParkingTicket t = new ParkingTicket();
        t.setId(TICKET_ID);
        t.setVehicle(aVehicle());
        t.setParkingSpot(aSpot());
        t.setEntryTime(LocalDateTime.now().minusHours(1));
        t.setTicketStatus(TicketStatus.ACTIVE);
        t.setCreatedAt(LocalDateTime.now().minusHours(1));
        return t;
    }

    public static ParkingTicket aClosedTicket() {
        ParkingTicket t = anActiveTicket();
        t.setExitTime(LocalDateTime.now());
        t.setFee(new BigDecimal("2.00"));
        t.setTicketStatus(TicketStatus.CLOSED);
        return t;
    }

    public static User anAdmin() {
        User u = new User();
        u.setId(USER_ID);
        u.setUsername("admin");
        u.setPassword("$2a$10$encodedpassword");
        u.setFullName("System Administrator");
        u.setEmail("admin@test.com");
        u.setRole(Role.ADMIN);
        u.setEnabled(true);
        return u;
    }

    public static User anOperator() {
        User u = new User();
        u.setId("operator-uuid-001");
        u.setUsername("operator");
        u.setPassword("$2a$10$encodedpassword");
        u.setFullName("Parking Operator");
        u.setEmail("operator@test.com");
        u.setRole(Role.OPERATOR);
        u.setEnabled(true);
        return u;
    }
}

