package com.smartparking.repository;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, String> {

    List<ParkingSpot> findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
            SpotType spotType, SpotStatus spotStatus);

    List<ParkingSpot> findBySpotStatusOrderByFloorNumberAscSpotNumberAsc(SpotStatus spotStatus);

    List<ParkingSpot> findBySpotTypeOrderByFloorNumberAscSpotNumberAsc(SpotType spotType);

    long countBySpotStatus(SpotStatus spotStatus);

    long countBySpotTypeAndSpotStatus(SpotType spotType, SpotStatus spotStatus);

    boolean existsBySpotNumber(String spotNumber);
}

