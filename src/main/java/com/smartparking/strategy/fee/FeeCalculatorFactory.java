package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;
import org.springframework.stereotype.Component;

/**
 * Factory that returns the appropriate {@link FeeCalculationStrategy}
 * for a given {@link VehicleType}.
 *
 * <p>Pattern: Factory Method — decouples service code from concrete strategy classes.
 */
@Component
public class FeeCalculatorFactory {

    private final MotorcycleFeeStrategy motorcycleFeeStrategy;
    private final CarFeeStrategy carFeeStrategy;
    private final BusFeeStrategy busFeeStrategy;

    public FeeCalculatorFactory(MotorcycleFeeStrategy motorcycleFeeStrategy,
            CarFeeStrategy carFeeStrategy, BusFeeStrategy busFeeStrategy) {
        this.motorcycleFeeStrategy = motorcycleFeeStrategy;
        this.carFeeStrategy = carFeeStrategy;
        this.busFeeStrategy = busFeeStrategy;
    }

    public FeeCalculationStrategy getStrategy(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> motorcycleFeeStrategy;
            case CAR        -> carFeeStrategy;
            case BUS        -> busFeeStrategy;
        };
    }
}

