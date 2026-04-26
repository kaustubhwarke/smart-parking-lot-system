package com.smartparking.controller;

import com.smartparking.dto.request.VehicleRequest;
import com.smartparking.dto.response.ApiResponse;
import com.smartparking.dto.response.VehicleResponse;
import com.smartparking.service.VehicleService;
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
@RequestMapping("/api/v1/vehicles")
@Tag(name = "Vehicles", description = "APIs for vehicle registration and lookup")
public class VehicleController {

    private static final Logger log = LoggerFactory.getLogger(VehicleController.class);

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @Operation(summary = "Register Vehicle", description = "Register a new vehicle in the system")
    public ResponseEntity<ApiResponse<VehicleResponse>> registerVehicle(
            @Valid @RequestBody VehicleRequest request) {

        VehicleResponse data = vehicleService.registerVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<VehicleResponse>builder()
                .success(true)
                .message("Vehicle registered successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @GetMapping("/{licensePlate}")
    @Operation(summary = "Get Vehicle by License Plate")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicle(
            @Parameter(description = "Vehicle license plate") @PathVariable String licensePlate) {

        VehicleResponse data = vehicleService.getVehicleByLicensePlate(licensePlate);
        return ResponseEntity.ok(ApiResponse.<VehicleResponse>builder()
                .success(true)
                .message("Vehicle retrieved successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }

    @GetMapping
    @Operation(summary = "Get All Vehicles", description = "List all registered vehicles")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAllVehicles() {

        List<VehicleResponse> data = vehicleService.getAllVehicles();
        return ResponseEntity.ok(ApiResponse.<List<VehicleResponse>>builder()
                .success(true)
                .message("Vehicles retrieved successfully")
                .data(data)
                .traceId(TraceContext.getTraceId())
                .spanId(TraceContext.getSpanId())
                .build());
    }
}

