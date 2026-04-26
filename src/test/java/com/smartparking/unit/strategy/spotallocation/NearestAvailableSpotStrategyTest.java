package com.smartparking.unit.strategy.spotallocation;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import com.smartparking.enums.VehicleType;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.strategy.spotallocation.NearestAvailableSpotStrategy;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NearestAvailableSpotStrategy Unit Tests")
class NearestAvailableSpotStrategyTest {

    @Mock
    private ParkingSpotRepository parkingSpotRepository;
    @InjectMocks
    private NearestAvailableSpotStrategy strategy;

    private ParkingSpot smallSpot, mediumSpot, largeSpot;

    @BeforeEach
    void setUp() {
        smallSpot = TestDataFactory.aSpot(SpotType.SMALL, SpotStatus.AVAILABLE);
        mediumSpot = TestDataFactory.aSpot(SpotType.MEDIUM, SpotStatus.AVAILABLE);
        largeSpot = TestDataFactory.aSpot(SpotType.LARGE, SpotStatus.AVAILABLE);
    }

    // ── MOTORCYCLE (priority: SMALL → MEDIUM → LARGE) ─────────────────────────

    @Test
    @DisplayName("MOTORCYCLE should get SMALL spot when available")
    void allocate_motorcycle_smallAvailable_shouldReturnSmall() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.SMALL, SpotStatus.AVAILABLE)).thenReturn(List.of(smallSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.MOTORCYCLE);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.SMALL);
    }

    @Test
    @DisplayName("MOTORCYCLE should fall back to MEDIUM when no SMALL available")
    void allocate_motorcycle_noSmall_shouldReturnMedium() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.SMALL, SpotStatus.AVAILABLE)).thenReturn(Collections.emptyList());
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(List.of(mediumSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.MOTORCYCLE);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.MEDIUM);
    }

    @Test
    @DisplayName("MOTORCYCLE should fall back to LARGE when no SMALL or MEDIUM available")
    void allocate_motorcycle_noSmallNoMedium_shouldReturnLarge() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.SMALL, SpotStatus.AVAILABLE)).thenReturn(Collections.emptyList());
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(Collections.emptyList());
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.LARGE, SpotStatus.AVAILABLE)).thenReturn(List.of(largeSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.MOTORCYCLE);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.LARGE);
    }

    // ── CAR (priority: MEDIUM → LARGE) ────────────────────────────────────────

    @Test
    @DisplayName("CAR should get MEDIUM spot when available")
    void allocate_car_mediumAvailable_shouldReturnMedium() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(List.of(mediumSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.CAR);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.MEDIUM);
    }

    @Test
    @DisplayName("CAR should fall back to LARGE when no MEDIUM available")
    void allocate_car_noMedium_shouldReturnLarge() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(Collections.emptyList());
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.LARGE, SpotStatus.AVAILABLE)).thenReturn(List.of(largeSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.CAR);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.LARGE);
    }

    // ── BUS (priority: LARGE only) ────────────────────────────────────────────

    @Test
    @DisplayName("BUS should get LARGE spot when available")
    void allocate_bus_largeAvailable_shouldReturnLarge() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.LARGE, SpotStatus.AVAILABLE)).thenReturn(List.of(largeSpot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.BUS);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSpotType()).isEqualTo(SpotType.LARGE);
    }

    // ── No Spot Available ─────────────────────────────────────────────────────

    @Test
    @DisplayName("should return empty Optional when no spots available for vehicle type")
    void allocate_noSpotsAvailable_shouldReturnEmpty() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                any(SpotType.class), eq(SpotStatus.AVAILABLE))).thenReturn(Collections.emptyList());
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.CAR);
        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return nearest spot (lowest floor, first spot number)")
    void allocate_multipleSpots_shouldReturnFirst() {
        // Arrange – repository returns spots in order (floor1, floor2)
        ParkingSpot floor1Spot = TestDataFactory.aSpot(SpotType.MEDIUM, SpotStatus.AVAILABLE);
        floor1Spot.setFloorNumber(1);
        ParkingSpot floor2Spot = TestDataFactory.aSpot(SpotType.MEDIUM, SpotStatus.AVAILABLE);
        floor2Spot.setFloorNumber(2);

        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(List.of(floor1Spot, floor2Spot));
        // Act
        Optional<ParkingSpot> result = strategy.allocate(VehicleType.CAR);
        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getFloorNumber()).isEqualTo(1);
    }
}

