package com.smartparking.strategy.fee;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/** $5.00 / hour for buses. Minimum charge: 1 hour. */
@Component
public class BusFeeStrategy implements FeeCalculationStrategy {

    private static final BigDecimal RATE = new BigDecimal("5.00");

    @Override
    public BigDecimal calculate(LocalDateTime entryTime, LocalDateTime exitTime) {
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        long hours = Math.max(1L, (long) Math.ceil(minutes / 60.0));
        return RATE.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }
}

