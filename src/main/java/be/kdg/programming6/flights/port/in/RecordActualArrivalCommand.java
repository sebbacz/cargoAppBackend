package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.Objects;

public record RecordActualArrivalCommand(
        FlightId flightId,
        OffsetDateTime ata
) {
    public RecordActualArrivalCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(ata, "ata must not be null");
    }
}
