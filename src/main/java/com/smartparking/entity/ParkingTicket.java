package com.smartparking.entity;

import com.smartparking.enums.TicketStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_tickets")
public class ParkingTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spot_id", nullable = false)
    private ParkingSpot parkingSpot;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @Column(name = "fee", precision = 10, scale = 2)
    private BigDecimal fee;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_status", nullable = false, length = 20)
    private TicketStatus ticketStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public ParkingTicket() {
    }

    public ParkingTicket(String id, Vehicle vehicle, ParkingSpot parkingSpot,
                         LocalDateTime entryTime, LocalDateTime exitTime,
                         BigDecimal fee, TicketStatus ticketStatus, LocalDateTime createdAt) {
        this.id = id;
        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.fee = fee;
        this.ticketStatus = ticketStatus;
        this.createdAt = createdAt;
    }

    // Getters
    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public void setParkingSpot(ParkingSpot parkingSpot) {
        this.parkingSpot = parkingSpot;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public void setTicketStatus(TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private Vehicle vehicle;
        private ParkingSpot parkingSpot;
        private LocalDateTime entryTime;
        private LocalDateTime exitTime;
        private BigDecimal fee;
        private TicketStatus ticketStatus;
        private LocalDateTime createdAt;

        public Builder id(String v) {
            this.id = v;
            return this;
        }

        public Builder vehicle(Vehicle v) {
            this.vehicle = v;
            return this;
        }

        public Builder parkingSpot(ParkingSpot v) {
            this.parkingSpot = v;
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

        public Builder createdAt(LocalDateTime v) {
            this.createdAt = v;
            return this;
        }

        public ParkingTicket build() {
            return new ParkingTicket(id, vehicle, parkingSpot, entryTime,
                    exitTime, fee, ticketStatus, createdAt);
        }
    }
}
