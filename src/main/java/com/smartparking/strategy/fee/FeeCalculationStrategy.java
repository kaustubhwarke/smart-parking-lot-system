package com.smartparking.strategy.fee;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Strategy interface for parking fee calculation.
 * Implement this to support different pricing models per vehicle type.
 */
public interface FeeCalculationStrategy {

    /**
     * Calculates the total parking fee.
     *
     * @param entryTime when the vehicle checked in
     * @param exitTime  when the vehicle checked out
     * @return total fee rounded to 2 decimal places
     */
    BigDecimal calculate(LocalDateTime entryTime, LocalDateTime exitTime);
}

