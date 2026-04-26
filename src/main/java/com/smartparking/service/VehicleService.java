package com.smartparking.service;

import com.smartparking.dto.request.VehicleRequest;
import com.smartparking.dto.response.VehicleResponse;

import java.util.List;

public interface VehicleService {

    VehicleResponse registerVehicle(VehicleRequest request);

    VehicleResponse getVehicleByLicensePlate(String licensePlate);

    List<VehicleResponse> getAllVehicles();
}

