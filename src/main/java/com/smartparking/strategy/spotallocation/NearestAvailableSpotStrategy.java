package com.smartparking.strategy.spotallocation;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import com.smartparking.enums.VehicleType;
import com.smartparking.repository.ParkingSpotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Default spot allocation strategy: assigns the nearest available spot
 * (lowest floor, then lowest spot number) from the vehicle's preferred spot-type list.
 *
 * <p>Priority rules:
 * <ul>
 *   <li>MOTORCYCLE → SMALL → MEDIUM → LARGE</li>
 *   <li>CAR        → MEDIUM → LARGE</li>
 *   <li>BUS        → LARGE only</li>
 * </ul>
 */
@Component
public class NearestAvailableSpotStrategy implements SpotAllocationStrategy {

    private static final Logger log = LoggerFactory.getLogger(NearestAvailableSpotStrategy.class);

    private final ParkingSpotRepository parkingSpotRepository;

    public NearestAvailableSpotStrategy(ParkingSpotRepository parkingSpotRepository) {
        this.parkingSpotRepository = parkingSpotRepository;
    }

    @Override
    public Optional<ParkingSpot> allocate(VehicleType vehicleType) {
        List<SpotType> priority = getPriority(vehicleType);

        for (SpotType spotType : priority) {
            List<ParkingSpot> candidates = parkingSpotRepository
                    .findBySpotTypeAndSpotStatusOrderByFloorNumberAscSpotNumberAsc(
                            spotType, SpotStatus.AVAILABLE);

            if (!candidates.isEmpty()) {
                ParkingSpot chosen = candidates.get(0);
                log.debug("Spot allocated: spotNumber={} floor={} type={} for vehicleType={}",
                        chosen.getSpotNumber(), chosen.getFloorNumber(), spotType, vehicleType);
                return Optional.of(chosen);
            }
        }

        log.warn("No available spot found for vehicleType={}", vehicleType);
        return Optional.empty();
    }

    private List<SpotType> getPriority(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> List.of(SpotType.SMALL, SpotType.MEDIUM, SpotType.LARGE);
            case CAR -> List.of(SpotType.MEDIUM, SpotType.LARGE);
            case BUS -> List.of(SpotType.LARGE);
        };
    }
}

