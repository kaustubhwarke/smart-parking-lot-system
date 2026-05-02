package com.smartparking.unit.service;

import com.smartparking.dto.request.CheckInRequest;
import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.dto.response.ParkingTicketResponse;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.*;
import com.smartparking.exception.InvalidOperationException;
import com.smartparking.exception.NoAvailableSpotException;
import com.smartparking.exception.ResourceNotFoundException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.mapper.ParkingSpotMapper;
import com.smartparking.mapper.ParkingTicketMapper;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.impl.ParkingServiceImpl;
import com.smartparking.strategy.fee.FeeCalculationStrategy;
import com.smartparking.strategy.fee.FeeCalculatorFactory;
import com.smartparking.strategy.spotallocation.SpotAllocationStrategy;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ParkingServiceImpl Unit Tests")
class ParkingServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private ParkingSpotRepository parkingSpotRepository;
    @Mock
    private ParkingTicketRepository parkingTicketRepository;
    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;
    @Mock
    private FeeCalculatorFactory feeCalculatorFactory;
    @Mock
    private ParkingTicketMapper parkingTicketMapper;
    @Mock
    private ParkingSpotMapper parkingSpotMapper;
    @Mock
    private FeeCalculationStrategy feeCalculationStrategy;
    @InjectMocks
    private ParkingServiceImpl parkingService;

    private Vehicle vehicle;
    private ParkingSpot spot;
    private ParkingTicket activeTicket;
    private ParkingTicketResponse ticketResponse;
    private CheckInRequest checkInRequest;

    @BeforeEach
    void setUp() {
        vehicle = TestDataFactory.aVehicle();
        spot = TestDataFactory.aSpot();
        activeTicket = TestDataFactory.anActiveTicket();

        ticketResponse = ParkingTicketResponse.builder()
                .ticketId(TestDataFactory.TICKET_ID)
                .licensePlate(TestDataFactory.LICENSE_PLATE)
                .vehicleType(VehicleType.CAR)
                .spotNumber(TestDataFactory.SPOT_NUMBER)
                .floorNumber(TestDataFactory.FLOOR_NUMBER)
                .ticketStatus(TicketStatus.ACTIVE)
                .build();

        checkInRequest = new CheckInRequest();
        checkInRequest.setLicensePlate(TestDataFactory.LICENSE_PLATE);
        checkInRequest.setOwnerName(TestDataFactory.OWNER_NAME);
        checkInRequest.setVehicleType(VehicleType.CAR);
    }

    // ── checkIn ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("checkIn should create ticket and return response when vehicle is not parked")
    void checkIn_newVehicle_shouldCreateTicketAndReturn() {
        // Arrange
        when(parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                TestDataFactory.LICENSE_PLATE, TicketStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.findByLicensePlate(TestDataFactory.LICENSE_PLATE))
                .thenReturn(Optional.of(vehicle));
        when(spotAllocationStrategy.allocate(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(parkingSpotRepository.save(spot)).thenReturn(spot);
        when(parkingTicketRepository.save(any(ParkingTicket.class))).thenReturn(activeTicket);
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(ticketResponse);
        // Act
        ParkingTicketResponse result = parkingService.checkIn(checkInRequest);
        // Assert
        assertThat(result.getTicketId()).isEqualTo(TestDataFactory.TICKET_ID);
        assertThat(result.getTicketStatus()).isEqualTo(TicketStatus.ACTIVE);
        verify(parkingSpotRepository).save(spot);
        verify(parkingTicketRepository).save(any(ParkingTicket.class));
        assertThat(spot.getSpotStatus()).isEqualTo(SpotStatus.OCCUPIED);
    }

    @Test
    @DisplayName("checkIn should auto-create vehicle record when not registered")
    void checkIn_unregisteredVehicle_shouldAutoCreateVehicle() {
        // Arrange
        when(parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                TestDataFactory.LICENSE_PLATE, TicketStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.findByLicensePlate(TestDataFactory.LICENSE_PLATE))
                .thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);
        when(spotAllocationStrategy.allocate(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(parkingSpotRepository.save(spot)).thenReturn(spot);
        when(parkingTicketRepository.save(any(ParkingTicket.class))).thenReturn(activeTicket);
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(ticketResponse);
        // Act
        parkingService.checkIn(checkInRequest);
        // Assert – vehicle was auto-created
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("checkIn should throw VehicleAlreadyParkedException when vehicle has active ticket")
    void checkIn_vehicleAlreadyParked_shouldThrowException() {
        // Arrange
        when(parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                TestDataFactory.LICENSE_PLATE, TicketStatus.ACTIVE)).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> parkingService.checkIn(checkInRequest))
                .isInstanceOf(VehicleAlreadyParkedException.class);
        verifyNoInteractions(spotAllocationStrategy, parkingSpotRepository);
    }

    @Test
    @DisplayName("checkIn should throw NoAvailableSpotException when no spot found")
    void checkIn_noSpotAvailable_shouldThrowException() {
        // Arrange
        when(parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                TestDataFactory.LICENSE_PLATE, TicketStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.findByLicensePlate(TestDataFactory.LICENSE_PLATE))
                .thenReturn(Optional.of(vehicle));
        when(spotAllocationStrategy.allocate(VehicleType.CAR)).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> parkingService.checkIn(checkInRequest))
                .isInstanceOf(NoAvailableSpotException.class);
        verify(parkingTicketRepository, never()).save(any());
    }

    @Test
    @DisplayName("checkIn should normalise license plate to uppercase")
    void checkIn_lowercasePlate_shouldNormalisePlate() {
        // Arrange
        checkInRequest.setLicensePlate("mh12ab1234");
        when(parkingTicketRepository.existsByVehicle_LicensePlateAndTicketStatus(
                "MH12AB1234", TicketStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.findByLicensePlate("MH12AB1234")).thenReturn(Optional.of(vehicle));
        when(spotAllocationStrategy.allocate(VehicleType.CAR)).thenReturn(Optional.of(spot));
        when(parkingSpotRepository.save(spot)).thenReturn(spot);
        when(parkingTicketRepository.save(any())).thenReturn(activeTicket);
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(ticketResponse);
        // Act
        parkingService.checkIn(checkInRequest);
        // Assert
        verify(parkingTicketRepository).existsByVehicle_LicensePlateAndTicketStatus(
                "MH12AB1234", TicketStatus.ACTIVE);
    }

    // ── checkOut ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("checkOut should close ticket, calculate fee, and free the spot")
    void checkOut_activeTicket_shouldCloseAndCalculateFee() {
        // Arrange
        BigDecimal fee = new BigDecimal("2.00");
        ParkingTicketResponse closedResponse = ParkingTicketResponse.builder()
                .ticketId(TestDataFactory.TICKET_ID).ticketStatus(TicketStatus.CLOSED)
                .fee(fee).build();
        when(parkingTicketRepository.findById(TestDataFactory.TICKET_ID))
                .thenReturn(Optional.of(activeTicket));
        when(feeCalculatorFactory.getStrategy(VehicleType.CAR))
                .thenReturn(feeCalculationStrategy);
        when(feeCalculationStrategy.calculate(any(), any())).thenReturn(fee);
        when(parkingTicketRepository.save(activeTicket)).thenReturn(activeTicket);
        when(parkingSpotRepository.save(any(ParkingSpot.class))).thenReturn(activeTicket.getParkingSpot());
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(closedResponse);
        // Act
        ParkingTicketResponse result = parkingService.checkOut(TestDataFactory.TICKET_ID);
        // Assert
        assertThat(result.getTicketStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThat(result.getFee()).isEqualByComparingTo(fee);
        assertThat(activeTicket.getTicketStatus()).isEqualTo(TicketStatus.CLOSED);
        assertThat(activeTicket.getParkingSpot().getSpotStatus()).isEqualTo(SpotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("checkOut should throw ResourceNotFoundException when ticket not found")
    void checkOut_ticketNotFound_shouldThrow404() {
        // Arrange
        when(parkingTicketRepository.findById("unknown-id")).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> parkingService.checkOut("unknown-id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("checkOut should throw InvalidOperationException when ticket is already closed")
    void checkOut_ticketAlreadyClosed_shouldThrow400() {
        // Arrange
        ParkingTicket closedTicket = TestDataFactory.aClosedTicket();
        when(parkingTicketRepository.findById(TestDataFactory.TICKET_ID))
                .thenReturn(Optional.of(closedTicket));
        // Act + Assert
        assertThatThrownBy(() -> parkingService.checkOut(TestDataFactory.TICKET_ID))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("already closed");
    }

    // ── getTicket ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getTicket should return response when ticket exists")
    void getTicket_exists_shouldReturn() {
        // Arrange
        when(parkingTicketRepository.findById(TestDataFactory.TICKET_ID))
                .thenReturn(Optional.of(activeTicket));
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(ticketResponse);
        // Act
        ParkingTicketResponse result = parkingService.getTicket(TestDataFactory.TICKET_ID);
        // Assert
        assertThat(result.getTicketId()).isEqualTo(TestDataFactory.TICKET_ID);
    }

    @Test
    @DisplayName("getTicket should throw ResourceNotFoundException when ticket not found")
    void getTicket_notFound_shouldThrow404() {
        // Arrange
        when(parkingTicketRepository.findById("bad-id")).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> parkingService.getTicket("bad-id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── getActiveTickets ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getActiveTickets should return list of active ticket responses")
    void getActiveTickets_shouldReturnList() {
        // Arrange
        when(parkingTicketRepository.findByTicketStatus(TicketStatus.ACTIVE))
                .thenReturn(List.of(activeTicket));
        when(parkingTicketMapper.toResponse(activeTicket)).thenReturn(ticketResponse);
        // Act
        List<ParkingTicketResponse> result = parkingService.getActiveTickets();
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTicketStatus()).isEqualTo(TicketStatus.ACTIVE);
    }

    // ── getAllSpots ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllSpots with no filters should return all spots")
    void getAllSpots_noFilters_shouldReturnAll() {
        // Arrange
        ParkingSpotResponse spotResp = ParkingSpotResponse.builder()
                .id(TestDataFactory.SPOT_ID).spotType(SpotType.MEDIUM)
                .spotStatus(SpotStatus.AVAILABLE).build();
        when(parkingSpotRepository.findAll()).thenReturn(List.of(spot));
        when(parkingSpotMapper.toResponse(spot)).thenReturn(spotResp);
        // Act
        List<ParkingSpotResponse> result = parkingService.getAllSpots(null, null);
        // Assert
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getAllSpots with type filter should query by type")
    void getAllSpots_withTypeFilter_shouldQueryByType() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeOrderByFloorNumberAscSpotNumberAsc(SpotType.MEDIUM))
                .thenReturn(List.of(spot));
        when(parkingSpotMapper.toResponse(spot)).thenReturn(mock(ParkingSpotResponse.class));
        // Act
        parkingService.getAllSpots(SpotType.MEDIUM, null);
        // Assert
        verify(parkingSpotRepository).findBySpotTypeOrderByFloorNumberAscSpotNumberAsc(SpotType.MEDIUM);
    }

    @Test
    @DisplayName("getAllSpots with available=true filter should query AVAILABLE status")
    void getAllSpots_withAvailableTrue_shouldQueryAvailableStatus() {
        // Arrange
        when(parkingSpotRepository.findBySpotStatusOrderByFloorNumberAscSpotNumberAsc(SpotStatus.AVAILABLE))
                .thenReturn(List.of(spot));
        when(parkingSpotMapper.toResponse(spot)).thenReturn(mock(ParkingSpotResponse.class));
        // Act
        parkingService.getAllSpots(null, true);
        // Assert
        verify(parkingSpotRepository).findBySpotStatusOrderByFloorNumberAscSpotNumberAsc(SpotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("getAllSpots with both filters should query by type and status")
    void getAllSpots_withBothFilters_shouldQueryByTypeAndStatus() {
        // Arrange
        when(parkingSpotRepository.findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                SpotType.MEDIUM, SpotStatus.AVAILABLE)).thenReturn(List.of(spot));
        when(parkingSpotMapper.toResponse(spot)).thenReturn(mock(ParkingSpotResponse.class));
        // Act
        parkingService.getAllSpots(SpotType.MEDIUM, true);
        // Assert
        verify(parkingSpotRepository)
                .findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                        SpotType.MEDIUM, SpotStatus.AVAILABLE);
    }
}

