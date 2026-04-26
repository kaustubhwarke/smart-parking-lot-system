package com.smartparking.dto.request;

import com.smartparking.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request payload for vehicle check-in.
 * Automatically creates the vehicle record if not already registered.
 */
@Schema(description = "Request body for parking check-in")
public class CheckInRequest {

    @NotBlank(message = "License plate is required")
    @Pattern(regexp = "^[A-Za-z0-9\\-]{2,15}$", message = "License plate must be 2-15 alphanumeric characters")
    @Schema(description = "Vehicle license plate number", example = "MH12AB1234")
    private String licensePlate;

    @NotBlank(message = "Owner name is required")
    @Schema(description = "Name of the vehicle owner", example = "Kaustubh Warke")
    private String ownerName;

    @NotNull(message = "Vehicle type is required")
    @Schema(description = "Type of vehicle", example = "CAR")
    private VehicleType vehicleType;

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String v) {
        this.licensePlate = v;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String v) {
        this.ownerName = v;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType v) {
        this.vehicleType = v;
    }
}

