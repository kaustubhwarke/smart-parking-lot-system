package com.smartparking.unit.strategy.fee;

import com.smartparking.enums.VehicleType;
import com.smartparking.strategy.fee.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("FeeCalculatorFactory Unit Tests")
class FeeCalculatorFactoryTest {

    @Mock
    private MotorcycleFeeStrategy motorcycleFeeStrategy;
    @Mock
    private CarFeeStrategy carFeeStrategy;
    @Mock
    private BusFeeStrategy busFeeStrategy;

    private FeeCalculatorFactory factory;

    @BeforeEach
    void setUp() {
        factory = new FeeCalculatorFactory(motorcycleFeeStrategy, carFeeStrategy, busFeeStrategy);
    }

    @Test
    @DisplayName("getStrategy(MOTORCYCLE) should return MotorcycleFeeStrategy")
    void getStrategy_motorcycle_shouldReturnMotorcycleStrategy() {
        assertThat(factory.getStrategy(VehicleType.MOTORCYCLE)).isSameAs(motorcycleFeeStrategy);
    }

    @Test
    @DisplayName("getStrategy(CAR) should return CarFeeStrategy")
    void getStrategy_car_shouldReturnCarStrategy() {
        assertThat(factory.getStrategy(VehicleType.CAR)).isSameAs(carFeeStrategy);
    }

    @Test
    @DisplayName("getStrategy(BUS) should return BusFeeStrategy")
    void getStrategy_bus_shouldReturnBusStrategy() {
        assertThat(factory.getStrategy(VehicleType.BUS)).isSameAs(busFeeStrategy);
    }
}

