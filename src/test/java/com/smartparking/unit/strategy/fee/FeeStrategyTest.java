package com.smartparking.unit.strategy.fee;

import com.smartparking.strategy.fee.MotorcycleFeeStrategy;
import com.smartparking.strategy.fee.CarFeeStrategy;
import com.smartparking.strategy.fee.BusFeeStrategy;
import com.smartparking.strategy.fee.FeeCalculationStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Fee Strategy Unit Tests")
class FeeStrategyTest {

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static LocalDateTime t(int hoursAgo) {
        return LocalDateTime.now().minusHours(hoursAgo).minusMinutes(0);
    }

    private static LocalDateTime tMinutes(int minutesAgo) {
        return LocalDateTime.now().minusMinutes(minutesAgo);
    }

    // ── Motorcycle ($1.00/hr) ─────────────────────────────────────────────────

    @Nested
    @DisplayName("MotorcycleFeeStrategy")
    class MotorcycleFeeStrategyTests {

        private final FeeCalculationStrategy strategy = new MotorcycleFeeStrategy();

        @Test
        @DisplayName("less than 1 hour parked should charge minimum 1 hour = $1.00")
        void calculate_lessThanOneHour_shouldChargeMinimum() {
            BigDecimal fee = strategy.calculate(tMinutes(30), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("1.00"));
        }

        @Test
        @DisplayName("exactly 1 hour parked should charge $1.00")
        void calculate_exactlyOneHour_shouldChargeOneDollar() {
            BigDecimal fee = strategy.calculate(t(1), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("1.00"));
        }

        @Test
        @DisplayName("2 hours parked should charge $2.00")
        void calculate_twoHours_shouldChargeTwoDollars() {
            BigDecimal fee = strategy.calculate(t(2), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("2.00"));
        }

        @Test
        @DisplayName("1 hour 1 minute parked should ceil to 2 hours = $2.00")
        void calculate_oneHourOneMinute_shouldCeilToTwoHours() {
            LocalDateTime entry = LocalDateTime.now().minusHours(1).minusMinutes(1);
            BigDecimal fee = strategy.calculate(entry, LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("2.00"));
        }
    }

    // ── Car ($2.00/hr) ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("CarFeeStrategy")
    class CarFeeStrategyTests {

        private final FeeCalculationStrategy strategy = new CarFeeStrategy();

        @Test
        @DisplayName("less than 1 hour parked should charge minimum $2.00")
        void calculate_lessThanOneHour_shouldChargeMinimum() {
            BigDecimal fee = strategy.calculate(tMinutes(45), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("2.00"));
        }

        @Test
        @DisplayName("exactly 1 hour parked should charge $2.00")
        void calculate_exactlyOneHour_shouldChargeTwoDollars() {
            BigDecimal fee = strategy.calculate(t(1), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("2.00"));
        }

        @Test
        @DisplayName("3 hours parked should charge $6.00")
        void calculate_threeHours_shouldChargeSixDollars() {
            BigDecimal fee = strategy.calculate(t(3), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("6.00"));
        }

        @ParameterizedTest(name = "{0} mins → ${1}")
        @CsvSource({"30,2.00", "60,2.00", "61,4.00", "120,4.00", "121,6.00"})
        @DisplayName("should ceil minutes to hours and apply $2/hr rate")
        void calculate_variousMinutes_shouldApplyCorrectFee(int minutes, String expectedFee) {
            LocalDateTime entry = LocalDateTime.now().minusMinutes(minutes);
            BigDecimal fee = strategy.calculate(entry, LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal(expectedFee));
        }
    }

    // ── Bus ($5.00/hr) ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("BusFeeStrategy")
    class BusFeeStrategyTests {

        private final FeeCalculationStrategy strategy = new BusFeeStrategy();

        @Test
        @DisplayName("less than 1 hour parked should charge minimum $5.00")
        void calculate_lessThanOneHour_shouldChargeMinimum() {
            BigDecimal fee = strategy.calculate(tMinutes(20), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("5.00"));
        }

        @Test
        @DisplayName("exactly 2 hours parked should charge $10.00")
        void calculate_twoHours_shouldChargeTenDollars() {
            BigDecimal fee = strategy.calculate(t(2), LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("10.00"));
        }

        @Test
        @DisplayName("2 hours 30 minutes parked should ceil to 3 hours = $15.00")
        void calculate_twoHoursThirtyMinutes_shouldCeilToThreeHours() {
            LocalDateTime entry = LocalDateTime.now().minusHours(2).minusMinutes(30);
            BigDecimal fee = strategy.calculate(entry, LocalDateTime.now());
            assertThat(fee).isEqualByComparingTo(new BigDecimal("15.00"));
        }
    }
}

