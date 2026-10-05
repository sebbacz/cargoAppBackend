package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.Objects;

public record RecordActualDepartureCommand(
        FlightId flightId,
        OffsetDateTime atd
) {
    public RecordActualDepartureCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(atd, "atd must not be null");
    }
}
