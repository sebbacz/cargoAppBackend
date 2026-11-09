package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.readmodel.FlightChangeType;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

// time is the new ETD, ETA, ATD or ATA; finalising the load and removing the flight have none
public record ProjectFlightChangeCommand(UUID eventId, FlightId flightId, FlightChangeType type, OffsetDateTime time) {
    public ProjectFlightChangeCommand {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(flightId, "Flight ID must not be null");
        Objects.requireNonNull(type, "Type must not be null");
        if (time == null && type != FlightChangeType.LOAD_FINALISED && type != FlightChangeType.REMOVED) {
            throw new IllegalArgumentException("Time must not be null for " + type);
        }
    }
}
