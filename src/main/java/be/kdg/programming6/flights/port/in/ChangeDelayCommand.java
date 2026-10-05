package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.DelayCode;
import be.kdg.programming6.flights.domain.DelayId;

import java.util.Objects;

public record ChangeDelayCommand(
        FlightId flightId,
        DelayId delayId,
        DelayCode code,
        int minutes,
        String description
) {
    public ChangeDelayCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(delayId, "delayId must not be null");
        Objects.requireNonNull(code, "code must not be null");
        if (minutes < 1 || minutes > 720) throw new IllegalArgumentException("Delay minutes must be between 1 and 720");
    }
}
