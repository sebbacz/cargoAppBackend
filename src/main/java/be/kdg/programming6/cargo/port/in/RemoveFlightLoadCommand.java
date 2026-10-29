package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.common.FlightId;

import java.util.Objects;

public record RemoveFlightLoadCommand(FlightId flightId) {

    public RemoveFlightLoadCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
    }
}
