package com.smartparking.service.impl;

import com.smartparking.dto.request.VehicleRequest;
import com.smartparking.dto.response.VehicleResponse;
import com.smartparking.entity.Vehicle;
import com.smartparking.exception.DuplicateResourceException;
import com.smartparking.exception.ResourceNotFoundException;
import com.smartparking.mapper.VehicleMapper;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.VehicleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    private static final Logger log = LoggerFactory.getLogger(VehicleServiceImpl.class);

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleServiceImpl(VehicleRepository vehicleRepository, VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Override
    @Transactional
    public VehicleResponse registerVehicle(VehicleRequest request) {
        String plate = request.getLicensePlate().toUpperCase().trim();
        log.info("Registering vehicle: licensePlate={}", plate);

        if (vehicleRepository.existsByLicensePlate(plate)) {
            throw new DuplicateResourceException(
                    "Vehicle with license plate '" + plate + "' is already registered");
        }

        Vehicle vehicle = vehicleMapper.toEntity(request);
        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle registered: id={} plate={}", saved.getId(), plate);
        return vehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleByLicensePlate(String licensePlate) {
        String plate = licensePlate.toUpperCase().trim();
        log.info("Fetching vehicle: licensePlate={}", plate);
        Vehicle vehicle = vehicleRepository.findByLicensePlate(plate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", plate));
        return vehicleMapper.toResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        log.info("Fetching all vehicles");
        return vehicleRepository.findAll().stream()
                .map(vehicleMapper::toResponse)
                .collect(Collectors.toList());
    }
}

