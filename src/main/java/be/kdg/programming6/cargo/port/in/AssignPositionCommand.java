package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.common.FlightId;

import java.util.Objects;


public record AssignPositionCommand(
        FlightId flightId,
        UldCode uldCode,
        Position position
) {
    public AssignPositionCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(uldCode, "uldCode must not be null");
        Objects.requireNonNull(position, "position must not be null");
    }
}
