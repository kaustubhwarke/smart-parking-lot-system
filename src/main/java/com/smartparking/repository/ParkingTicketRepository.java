package com.smartparking.repository;

import com.smartparking.entity.ParkingTicket;
import com.smartparking.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, String> {

    Optional<ParkingTicket> findByVehicle_LicensePlateAndTicketStatus(
            String licensePlate, TicketStatus ticketStatus);

    List<ParkingTicket> findByTicketStatus(TicketStatus ticketStatus);

    List<ParkingTicket> findByVehicle_Id(String vehicleId);

    boolean existsByVehicle_LicensePlateAndTicketStatus(
            String licensePlate, TicketStatus ticketStatus);
}

