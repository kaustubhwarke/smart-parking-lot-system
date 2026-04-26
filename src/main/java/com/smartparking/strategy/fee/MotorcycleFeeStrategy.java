package com.smartparking.strategy.fee;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/** $1.00 / hour for motorcycles. Minimum charge: 1 hour. */
@Component
public class MotorcycleFeeStrategy implements FeeCalculationStrategy {

    private static final BigDecimal RATE = new BigDecimal("1.00");

    @Override
    public BigDecimal calculate(LocalDateTime entryTime, LocalDateTime exitTime) {
        long hours = ceilHours(entryTime, exitTime);
        return RATE.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    private long ceilHours(LocalDateTime entry, LocalDateTime exit) {
        long minutes = Duration.between(entry, exit).toMinutes();
        return Math.max(1L, (long) Math.ceil(minutes / 60.0));
    }
}

