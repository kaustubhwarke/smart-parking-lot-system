package com.smartparking.dto.response;

import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;

public class ParkingSpotResponse {
    private final String id;
    private final String spotNumber;
    private final int floorNumber;
    private final SpotType spotType;
    private final SpotStatus spotStatus;

    private ParkingSpotResponse(Builder b) {
        this.id = b.id;
        this.spotNumber = b.spotNumber;
        this.floorNumber = b.floorNumber;
        this.spotType = b.spotType;
        this.spotStatus = b.spotStatus;
    }

    public String getId() {
        return id;
    }

    public String getSpotNumber() {
        return spotNumber;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getSpotStatus() {
        return spotStatus;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id, spotNumber;
        private int floorNumber;
        private SpotType spotType;
        private SpotStatus spotStatus;

        public Builder id(String v) {
            this.id = v;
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

        public Builder spotType(SpotType v) {
            this.spotType = v;
            return this;
        }

        public Builder spotStatus(SpotStatus v) {
            this.spotStatus = v;
            return this;
        }

        public ParkingSpotResponse build() {
            return new ParkingSpotResponse(this);
        }
    }
}
