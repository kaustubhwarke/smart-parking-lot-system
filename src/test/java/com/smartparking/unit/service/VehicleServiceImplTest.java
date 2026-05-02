package com.smartparking.unit.service;

import com.smartparking.dto.request.VehicleRequest;
import com.smartparking.dto.response.VehicleResponse;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.DuplicateResourceException;
import com.smartparking.exception.ResourceNotFoundException;
import com.smartparking.mapper.VehicleMapper;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.impl.VehicleServiceImpl;
import com.smartparking.testutil.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehicleServiceImpl Unit Tests")
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private VehicleMapper vehicleMapper;
    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private Vehicle vehicle;
    private VehicleResponse vehicleResponse;
    private VehicleRequest vehicleRequest;

    @BeforeEach
    void setUp() {
        vehicle = TestDataFactory.aVehicle();

        vehicleResponse = VehicleResponse.builder()
                .id(TestDataFactory.VEHICLE_ID)
                .licensePlate(TestDataFactory.LICENSE_PLATE)
                .ownerName(TestDataFactory.OWNER_NAME)
                .vehicleType(VehicleType.CAR)
                .build();

        vehicleRequest = new VehicleRequest();
        vehicleRequest.setLicensePlate(TestDataFactory.LICENSE_PLATE);
        vehicleRequest.setOwnerName(TestDataFactory.OWNER_NAME);
        vehicleRequest.setVehicleType(VehicleType.CAR);
    }

    // ── registerVehicle ───────────────────────────────────────────────────────

    @Test
    @DisplayName("registerVehicle should save vehicle and return DTO on success")
    void registerVehicle_newPlate_shouldSaveAndReturnResponse() {
        // Arrange
        when(vehicleRepository.existsByLicensePlate(TestDataFactory.LICENSE_PLATE)).thenReturn(false);
        when(vehicleMapper.toEntity(vehicleRequest)).thenReturn(vehicle);
        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);
        when(vehicleMapper.toResponse(vehicle)).thenReturn(vehicleResponse);
        // Act
        VehicleResponse result = vehicleService.registerVehicle(vehicleRequest);
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getLicensePlate()).isEqualTo(TestDataFactory.LICENSE_PLATE);
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("registerVehicle should throw DuplicateResourceException for existing plate")
    void registerVehicle_duplicatePlate_shouldThrowDuplicateException() {
        // Arrange
        when(vehicleRepository.existsByLicensePlate(TestDataFactory.LICENSE_PLATE)).thenReturn(true);
        // Act + Assert
        assertThatThrownBy(() -> vehicleService.registerVehicle(vehicleRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining(TestDataFactory.LICENSE_PLATE);
        verify(vehicleRepository, never()).save(any());
    }

    // ── getVehicleByLicensePlate ──────────────────────────────────────────────

    @Test
    @DisplayName("getVehicleByLicensePlate should return DTO when vehicle found")
    void getVehicleByLicensePlate_exists_shouldReturnResponse() {
        // Arrange
        when(vehicleRepository.findByLicensePlate(TestDataFactory.LICENSE_PLATE))
                .thenReturn(Optional.of(vehicle));
        when(vehicleMapper.toResponse(vehicle)).thenReturn(vehicleResponse);
        // Act
        VehicleResponse result = vehicleService.getVehicleByLicensePlate(TestDataFactory.LICENSE_PLATE);
        // Assert
        assertThat(result.getLicensePlate()).isEqualTo(TestDataFactory.LICENSE_PLATE);
    }

    @Test
    @DisplayName("getVehicleByLicensePlate should throw ResourceNotFoundException when not found")
    void getVehicleByLicensePlate_notFound_shouldThrowNotFoundException() {
        // Arrange
        when(vehicleRepository.findByLicensePlate("UNKNOWN")).thenReturn(Optional.empty());
        // Act + Assert
        assertThatThrownBy(() -> vehicleService.getVehicleByLicensePlate("UNKNOWN"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── getAllVehicles ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllVehicles should return list of all vehicle DTOs")
    void getAllVehicles_shouldReturnMappedList() {
        // Arrange
        when(vehicleRepository.findAll()).thenReturn(List.of(vehicle));
        when(vehicleMapper.toResponse(vehicle)).thenReturn(vehicleResponse);
        // Act
        List<VehicleResponse> result = vehicleService.getAllVehicles();
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLicensePlate()).isEqualTo(TestDataFactory.LICENSE_PLATE);
    }

    @Test
    @DisplayName("getAllVehicles should return empty list when no vehicles exist")
    void getAllVehicles_noVehicles_shouldReturnEmptyList() {
        // Arrange
        when(vehicleRepository.findAll()).thenReturn(List.of());
        // Act
        List<VehicleResponse> result = vehicleService.getAllVehicles();
        // Assert
        assertThat(result).isEmpty();
    }
}

