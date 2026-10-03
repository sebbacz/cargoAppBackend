package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.common.FlightId;

import java.util.Objects;


public record DeclareLoadFinalCommand(
        FlightId flightId,
        boolean softWarningsConfirmed
) {
    public DeclareLoadFinalCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
    }
}
