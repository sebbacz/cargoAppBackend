package be.kdg.programming6.flights.port.in;

import java.time.Duration;

// null fields mean no change
public record UpdateFlightPolicyCommand(
        Duration loadingWindowOpening,
        Duration loadingWindowClosing,
        Duration actualTimeTolerance,
        Integer flightRetentionDays
) {
    public UpdateFlightPolicyCommand {
        if (loadingWindowOpening != null && (loadingWindowOpening.isNegative() || loadingWindowOpening.isZero()))
            throw new IllegalArgumentException("Loading window opening must be positive");
        if (loadingWindowClosing != null && (loadingWindowClosing.isNegative() || loadingWindowClosing.isZero()))
            throw new IllegalArgumentException("Loading window closing must be positive");
        if (actualTimeTolerance != null && actualTimeTolerance.isNegative())
            throw new IllegalArgumentException("Actual time tolerance must not be negative");
        if (flightRetentionDays != null && flightRetentionDays < 1)
            throw new IllegalArgumentException("Flight retention must be at least 1 day");
    }
}
