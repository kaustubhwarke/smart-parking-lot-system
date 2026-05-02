package com.smartparking.integration;

import com.smartparking.dto.request.VehicleRequest;
import com.smartparking.enums.VehicleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Vehicle API Integration Tests")
class VehicleControllerIntegrationTest extends BaseIntegrationTest {

    // ── POST /api/v1/vehicles ─────────────────────────────────────────────────

    @Test
    @DisplayName("POST /vehicles with valid data should return 201 and vehicle")
    void registerVehicle_valid_shouldReturn201() throws Exception {
        VehicleRequest req = new VehicleRequest();
        req.setLicensePlate(uniquePlate());
        req.setOwnerName("Test Owner");
        req.setVehicleType(VehicleType.CAR);

        mockMvc.perform(withAdmin(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.licensePlate").value(req.getLicensePlate()))
                .andExpect(jsonPath("$.data.vehicleType").value("CAR"))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    @DisplayName("POST /vehicles with duplicate plate should return 409")
    void registerVehicle_duplicatePlate_shouldReturn409() throws Exception {
        String plate = uniquePlate();
        VehicleRequest req = new VehicleRequest();
        req.setLicensePlate(plate);
        req.setOwnerName("Owner");
        req.setVehicleType(VehicleType.MOTORCYCLE);

        // First registration succeeds
        mockMvc.perform(withAdmin(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isCreated());

        // Duplicate registration should fail
        mockMvc.perform(withAdmin(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("POST /vehicles with blank license plate should return 400")
    void registerVehicle_blankPlate_shouldReturn400() throws Exception {
        VehicleRequest req = new VehicleRequest();
        req.setLicensePlate("");
        req.setOwnerName("Owner");
        req.setVehicleType(VehicleType.CAR);

        mockMvc.perform(withAdmin(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @DisplayName("POST /vehicles without token should return 403")
    void registerVehicle_noToken_shouldReturn403() throws Exception {
        VehicleRequest req = new VehicleRequest();
        req.setLicensePlate(uniquePlate());
        req.setOwnerName("Owner");
        req.setVehicleType(VehicleType.CAR);

        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isForbidden());
    }

    // ── GET /api/v1/vehicles/{plate} ──────────────────────────────────────────

    @Test
    @DisplayName("GET /vehicles/{plate} for existing vehicle should return 200")
    void getVehicleByPlate_exists_shouldReturn200() throws Exception {
        // Arrange – register vehicle first
        String plate = uniquePlate();
        VehicleRequest req = new VehicleRequest();
        req.setLicensePlate(plate);
        req.setOwnerName("Get Test Owner");
        req.setVehicleType(VehicleType.BUS);
        mockMvc.perform(withAdmin(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON).content(json(req)))).andReturn();

        // Act + Assert
        mockMvc.perform(withAdmin(get("/api/v1/vehicles/" + plate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.licensePlate").value(plate))
                .andExpect(jsonPath("$.data.vehicleType").value("BUS"));
    }

    @Test
    @DisplayName("GET /vehicles/{plate} for unknown plate should return 404")
    void getVehicleByPlate_unknown_shouldReturn404() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/vehicles/UNKNOWN99")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404));
    }

    // ── GET /api/v1/vehicles ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /vehicles should return 200 with list of vehicles")
    void getAllVehicles_shouldReturn200WithList() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/vehicles")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("GET /vehicles with operator token should also return 200")
    void getAllVehicles_operatorToken_shouldReturn200() throws Exception {
        mockMvc.perform(withOperator(get("/api/v1/vehicles")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Trace headers X-Trace-Id and X-Span-Id should be in response")
    void response_shouldContainTraceHeaders() throws Exception {
        mockMvc.perform(withAdmin(get("/api/v1/vehicles")))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(header().exists("X-Span-Id"));
    }
}

