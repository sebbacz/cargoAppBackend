package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.util.Objects;

public record CreateFlightLoadCommand(
        FlightId flightId,
        AirportCode flightDestination
) {
    public CreateFlightLoadCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(flightDestination, "flightDestination must not be null");
    }
}
