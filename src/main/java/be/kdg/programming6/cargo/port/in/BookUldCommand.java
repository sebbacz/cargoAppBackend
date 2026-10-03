package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.util.Objects;


public record BookUldCommand(
        FlightId flightId,
        UldCode uldCode,
        Weight weight,
        AirportCode destination
) {
    public BookUldCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(uldCode, "uldCode must not be null");
        Objects.requireNonNull(weight, "weight must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
    }
}
