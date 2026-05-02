package com.smartparking.dto.response;

import com.smartparking.enums.VehicleType;

import java.time.LocalDateTime;

public class VehicleResponse {
    private final String id;
    private final String licensePlate;
    private final String ownerName;
    private final VehicleType vehicleType;
    private final LocalDateTime createdAt;

    private VehicleResponse(Builder b) {
        this.id = b.id;
        this.licensePlate = b.licensePlate;
        this.ownerName = b.ownerName;
        this.vehicleType = b.vehicleType;
        this.createdAt = b.createdAt;
    }

    public String getId() {
        return id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id, licensePlate, ownerName;
        private VehicleType vehicleType;
        private LocalDateTime createdAt;

        public Builder id(String v) {
            this.id = v;
            return this;
        }

        public Builder licensePlate(String v) {
            this.licensePlate = v;
            return this;
        }

        public Builder ownerName(String v) {
            this.ownerName = v;
            return this;
        }

        public Builder vehicleType(VehicleType v) {
            this.vehicleType = v;
            return this;
        }

        public Builder createdAt(LocalDateTime v) {
            this.createdAt = v;
            return this;
        }

        public VehicleResponse build() {
            return new VehicleResponse(this);
        }
    }
}
