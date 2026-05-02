package com.smartparking.integration;

import com.smartparking.dto.request.CheckInRequest;
import com.smartparking.enums.VehicleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Parking API Integration Tests")
class ParkingControllerIntegrationTest extends BaseIntegrationTest {

    // ── POST /api/v1/parking/checkin ──────────────────────────────────────────

    @Test
    @DisplayName("POST /checkin with valid CAR request should return 201 with MEDIUM spot")
    void checkIn_validCar_shouldReturn201WithMediumSpot() throws Exception {
        CheckInRequest req = buildCheckIn(uniquePlate(), VehicleType.CAR);

        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.ticketId").isNotEmpty())
                .andExpect(jsonPath("$.data.ticketStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.data.spotNumber").isNotEmpty())
                .andExpect(jsonPath("$.data.entryTime").isNotEmpty())
                .andExpect(jsonPath("$.data.fee").doesNotExist());
    }

    @Test
    @DisplayName("POST /checkin with MOTORCYCLE should allocate SMALL spot")
    void checkIn_motorcycle_shouldAllocateSmallSpot() throws Exception {
        CheckInRequest req = buildCheckIn(uniquePlate(), VehicleType.MOTORCYCLE);

        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.spotNumber").value(org.hamcrest.Matchers.containsString("S")));
    }

    @Test
    @DisplayName("POST /checkin with BUS should allocate LARGE spot")
    void checkIn_bus_shouldAllocateLargeSpot() throws Exception {
        CheckInRequest req = buildCheckIn(uniquePlate(), VehicleType.BUS);

        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.spotNumber").value(org.hamcrest.Matchers.containsString("L")));
    }

    @Test
    @DisplayName("POST /checkin for vehicle already parked should return 409")
    void checkIn_vehicleAlreadyParked_shouldReturn409() throws Exception {
        String plate = uniquePlate();
        CheckInRequest req = buildCheckIn(plate, VehicleType.CAR);

        // First check-in succeeds
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON).content(json(req))))
                .andExpect(status().isCreated());

        // Second check-in with same plate should conflict
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON).content(json(req))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("POST /checkin with blank license plate should return 400")
    void checkIn_blankPlate_shouldReturn400() throws Exception {
        CheckInRequest req = buildCheckIn("", VehicleType.CAR);

        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @DisplayName("POST /checkin without token should return 403")
    void checkIn_noToken_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(buildCheckIn(uniquePlate(), VehicleType.CAR))))
                .andExpect(status().isForbidden());
    }

    // ── POST /api/v1/parking/checkout/{ticketId} ──────────────────────────────

    @Test
    @DisplayName("POST /checkout with valid ticketId should return 200 with fee and CLOSED status")
    void checkOut_validTicket_shouldReturn200WithFee() throws Exception {
        // Arrange: check in first
        String plate = uniquePlate();
        MvcResult checkInResult = mockMvc.perform(withAdmin(
                        post("/api/v1/parking/checkin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(buildCheckIn(plate, VehicleType.CAR)))))
                .andReturn();
        String ticketId = extract(checkInResult, "/data/ticketId");

        // Act: check out
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkout/" + ticketId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ticketStatus").value("CLOSED"))
                .andExpect(jsonPath("$.data.fee").isNumber())
                .andExpect(jsonPath("$.data.exitTime").isNotEmpty());
    }

    @Test
    @DisplayName("POST /checkout for already-closed ticket should return 400")
    void checkOut_alreadyClosed_shouldReturn400() throws Exception {
        // Arrange: check in and check out
        String plate = uniquePlate();
        MvcResult r = mockMvc.perform(withAdmin(
                post("/api/v1/parking/checkin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(buildCheckIn(plate, VehicleType.CAR))))).andReturn();
        String ticketId = extract(r, "/data/ticketId");
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkout/" + ticketId))).andReturn();

        // Act: try to check out again
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkout/" + ticketId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("already closed")));
    }

    @Test
    @DisplayName("POST /checkout for unknown ticketId should return 404")
    void checkOut_unknownTicket_shouldReturn404() throws Exception {
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkout/nonexistent-id")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /checkout should free the parking spot for re-use")
    void checkOut_shouldFreeSpot() throws Exception {
        // Arrange: fill and free a spot
        String plate = uniquePlate();
        MvcResult r = mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(buildCheckIn(plate, VehicleType.CAR))))).andReturn();
        String ticketId = extract(r, "/data/ticketId");
        String spotNumber = extract(r, "/data/spotNumber");
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkout/" + ticketId))).andReturn();

        // Assert: spots endpoint shows that spot is now available again
        mockMvc.perform(withAdmin(get("/api/v1/parking/spots")
                        .param("available", "false")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.spotNumber=='" + spotNumber + "')]").doesNotExist());
    }

    // ── GET /api/v1/parking/ticket/{id} ──────────────────────────────────────

    @Test
    @DisplayName("GET /ticket/{id} for existing ticket should return 200")
    void getTicket_exists_shouldReturn200() throws Exception {
        // Arrange
        MvcResult r = mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(buildCheckIn(uniquePlate(), VehicleType.CAR))))).andReturn();
        String ticketId = extract(r, "/data/ticketId");

        mockMvc.perform(withAdmin(get("/api/v1/parking/ticket/" + ticketId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ticketId").value(ticketId))
                .andExpect(jsonPath("$.data.ticketStatus").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET /ticket/{id} for unknown id should return 404")
    void getTicket_unknownId_shouldReturn404() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/parking/ticket/bad-id")))
                .andExpect(status().isNotFound());
    }

    // ── GET /api/v1/parking/tickets/active ───────────────────────────────────

    @Test
    @DisplayName("GET /tickets/active should return list of active tickets")
    void getActiveTickets_shouldReturnActiveList() throws Exception {
        // Arrange: check in a vehicle
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(buildCheckIn(uniquePlate(), VehicleType.CAR))))).andReturn();

        mockMvc.perform(withAdmin(get("/api/v1/parking/tickets/active")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[*].ticketStatus",
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("ACTIVE"))));
    }

    // ── GET /api/v1/parking/spots ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /spots with no filters should return all 105 seeded spots")
    void getSpots_noFilter_shouldReturn105Spots() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/parking/spots")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(105));
    }

    @Test
    @DisplayName("GET /spots?type=SMALL should return only SMALL spots (30 total)")
    void getSpots_withTypeSmall_shouldReturn30Spots() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/parking/spots").param("type", "SMALL")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(30))
                .andExpect(jsonPath("$.data[0].spotType").value("SMALL"));
    }

    @Test
    @DisplayName("GET /spots?available=true should return only AVAILABLE spots")
    void getSpots_withAvailableTrue_shouldReturnOnlyAvailable() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/parking/spots").param("available", "true")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].spotStatus",
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("AVAILABLE"))));
    }

    @Test
    @DisplayName("GET /spots?type=MEDIUM&available=false should return only occupied MEDIUM spots")
    void getSpots_withTypeAndAvailableFalse_shouldReturnOccupiedMedium() throws Exception {
        // Arrange: occupy one medium spot
        mockMvc.perform(withAdmin(post("/api/v1/parking/checkin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(buildCheckIn(uniquePlate(), VehicleType.CAR))))).andReturn();

        mockMvc.perform(withAdmin(get("/api/v1/parking/spots")
                        .param("type", "MEDIUM").param("available", "false")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[*].spotStatus",
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("OCCUPIED"))));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private CheckInRequest buildCheckIn(String plate, VehicleType type) {
        CheckInRequest req = new CheckInRequest();
        req.setLicensePlate(plate);
        req.setOwnerName("Test Driver");
        req.setVehicleType(type);
        return req;
    }
}

