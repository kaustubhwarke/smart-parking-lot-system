package com.smartparking.dto.response;

import com.smartparking.enums.TicketStatus;
import com.smartparking.enums.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingTicketResponse {
    private final String ticketId;
    private final String vehicleId;
    private final String licensePlate;
    private final String ownerName;
    private final VehicleType vehicleType;
    private final String spotNumber;
    private final int floorNumber;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    private final BigDecimal fee;
    private final TicketStatus ticketStatus;

    private ParkingTicketResponse(Builder b) {
        this.ticketId = b.ticketId;
        this.vehicleId = b.vehicleId;
        this.licensePlate = b.licensePlate;
        this.ownerName = b.ownerName;
        this.vehicleType = b.vehicleType;
        this.spotNumber = b.spotNumber;
        this.floorNumber = b.floorNumber;
        this.entryTime = b.entryTime;
        this.exitTime = b.exitTime;
        this.fee = b.fee;
        this.ticketStatus = b.ticketStatus;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getVehicleId() {
        return vehicleId;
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

    public String getSpotNumber() {
        return spotNumber;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String ticketId, vehicleId, licensePlate, ownerName, spotNumber;
        private VehicleType vehicleType;
        private int floorNumber;
        private LocalDateTime entryTime, exitTime;
        private BigDecimal fee;
        private TicketStatus ticketStatus;

        public Builder ticketId(String v) {
            this.ticketId = v;
            return this;
        }

        public Builder vehicleId(String v) {
            this.vehicleId = v;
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

        public Builder spotNumber(String v) {
            this.spotNumber = v;
            return this;
        }

        public Builder floorNumber(int v) {
            this.floorNumber = v;
            return this;
        }

        public Builder entryTime(LocalDateTime v) {
            this.entryTime = v;
            return this;
        }

        public Builder exitTime(LocalDateTime v) {
            this.exitTime = v;
            return this;
        }

        public Builder fee(BigDecimal v) {
            this.fee = v;
            return this;
        }

        public Builder ticketStatus(TicketStatus v) {
            this.ticketStatus = v;
            return this;
        }

        public ParkingTicketResponse build() {
            return new ParkingTicketResponse(this);
        }
    }
}
