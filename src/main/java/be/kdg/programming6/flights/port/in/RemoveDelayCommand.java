package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.DelayId;

import java.util.Objects;

public record RemoveDelayCommand(
        FlightId flightId,
        DelayId delayId
) {
    public RemoveDelayCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(delayId, "delayId must not be null");
    }
}
