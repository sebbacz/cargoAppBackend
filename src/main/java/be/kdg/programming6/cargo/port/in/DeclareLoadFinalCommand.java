package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.common.FlightId;

import java.util.Objects;

// softWarningsConfirmed must be true when the check report has unconfirmed soft warnings
public record DeclareLoadFinalCommand(
        FlightId flightId,
        boolean softWarningsConfirmed
) {
    public DeclareLoadFinalCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
    }
}
