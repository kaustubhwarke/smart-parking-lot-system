package com.smartparking.entity;

import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import jakarta.persistence.*;

@Entity
@Table(name = "parking_spots")
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

    @Column(name = "spot_number", unique = true, nullable = false, length = 20)
    private String spotNumber;

    @Column(name = "floor_number", nullable = false)
    private int floorNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "spot_type", nullable = false, length = 20)
    private SpotType spotType;

    @Enumerated(EnumType.STRING)
    @Column(name = "spot_status", nullable = false, length = 20)
    private SpotStatus spotStatus;

    @Version
    @Column(name = "version")
    private Long version;

    public ParkingSpot() {
    }

    public ParkingSpot(String id, String spotNumber, int floorNumber,
                       SpotType spotType, SpotStatus spotStatus, Long version) {
        this.id = id;
        this.spotNumber = spotNumber;
        this.floorNumber = floorNumber;
        this.spotType = spotType;
        this.spotStatus = spotStatus;
        this.version = version;
    }

    // Getters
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

    public Long getVersion() {
        return version;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setSpotNumber(String spotNumber) {
        this.spotNumber = spotNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public void setSpotType(SpotType spotType) {
        this.spotType = spotType;
    }

    public void setSpotStatus(SpotStatus spotStatus) {
        this.spotStatus = spotStatus;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String spotNumber;
        private int floorNumber;
        private SpotType spotType;
        private SpotStatus spotStatus;
        private Long version;

        public Builder id(String id) {
            this.id = id;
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

        public Builder version(Long v) {
            this.version = v;
            return this;
        }

        public ParkingSpot build() {
            return new ParkingSpot(id, spotNumber, floorNumber, spotType, spotStatus, version);
        }
    }
}
