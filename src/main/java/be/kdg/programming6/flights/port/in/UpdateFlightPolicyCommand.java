package be.kdg.programming6.flights.port.in;

import java.time.Duration;

// null fields mean no change
public record UpdateFlightPolicyCommand(
        Duration loadingWindowOpening,
        Duration loadingWindowClosing,
        Duration actualTimeTolerance,
        Duration retention
) {
    public UpdateFlightPolicyCommand {
        if (loadingWindowOpening != null && (loadingWindowOpening.isNegative() || loadingWindowOpening.isZero()))
            throw new IllegalArgumentException("Loading window opening must be positive");
        if (loadingWindowClosing != null && (loadingWindowClosing.isNegative() || loadingWindowClosing.isZero()))
            throw new IllegalArgumentException("Loading window closing must be positive");
        if (actualTimeTolerance != null && actualTimeTolerance.isNegative())
            throw new IllegalArgumentException("Actual time tolerance must not be negative");
        if (retention != null && retention.toDays() < 1)
            throw new IllegalArgumentException("Retention must be at least one day");
    }
}
