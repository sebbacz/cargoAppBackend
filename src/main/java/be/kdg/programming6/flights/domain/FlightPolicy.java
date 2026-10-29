package be.kdg.programming6.flights.domain;

import java.time.Duration;
import java.time.LocalDate;

// configurable thresholds that flight behaviour
// changed by admin only
public record FlightPolicy(
        Duration loadingWindowOpening,
        Duration loadingWindowClosing,
        Duration actualTimeTolerance,
        Duration retention
) {
    public FlightPolicy {
        if (loadingWindowOpening == null || loadingWindowOpening.isNegative() || loadingWindowOpening.isZero())
            throw new IllegalArgumentException("Loading window opening must be positive");
        if (loadingWindowClosing == null || loadingWindowClosing.isNegative() || loadingWindowClosing.isZero())
            throw new IllegalArgumentException("Loading window closing must be positive");
        if (actualTimeTolerance == null || actualTimeTolerance.isNegative())
            throw new IllegalArgumentException("Actual time tolerance must not be negative");
        if (retention == null || retention.toDays() < 1)
            throw new IllegalArgumentException("Retention must be at least one day");
    }

    public static FlightPolicy defaults() {
        return new FlightPolicy(
                Duration.ofHours(12),
                Duration.ofMinutes(20),
                Duration.ofMinutes(5),
                Duration.ofDays(7));
    }

    // retention is measured from the scheduled departure date: flights on or before this date are removed
    public LocalDate lastExpiredDepartureDate(LocalDate today) {
        return today.minusDays(retention.toDays());
    }
}
