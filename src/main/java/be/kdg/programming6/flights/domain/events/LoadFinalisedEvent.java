package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

// the flight from cargo that the load is final
public record LoadFinalisedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId
) implements DomainEvent {

    public LoadFinalisedEvent(FlightId flightId) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId);
    }
}
