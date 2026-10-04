package be.kdg.programming6.flights.domain;

import java.time.Duration;

// configurable thresholds that govern flight behaviour; changed by admin only
public record FlightPolicy(
        Duration loadingWindowOpening,
        Duration loadingWindowClosing,
        Duration actualTimeTolerance,
        int flightRetentionDays
) {
    public FlightPolicy {
        if (loadingWindowOpening == null || loadingWindowOpening.isNegative() || loadingWindowOpening.isZero())
            throw new IllegalArgumentException("Loading window opening must be positive");
        if (loadingWindowClosing == null || loadingWindowClosing.isNegative() || loadingWindowClosing.isZero())
            throw new IllegalArgumentException("Loading window closing must be positive");
        if (actualTimeTolerance == null || actualTimeTolerance.isNegative())
            throw new IllegalArgumentException("Actual time tolerance must not be negative");
        if (flightRetentionDays < 1)
            throw new IllegalArgumentException("Flight retention must be at least 1 day");
    }

    public static FlightPolicy defaults() {
        return new FlightPolicy(
                Duration.ofHours(12),
                Duration.ofMinutes(20),
                Duration.ofMinutes(5),
                7);
    }
}
