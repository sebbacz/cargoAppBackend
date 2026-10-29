package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

// published by flights BC when the retention period removes a flight ->>> cargo BC removes its load
public record FlightRemovedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId
) implements DomainEvent {
    public FlightRemovedEvent(FlightId flightId) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId);
    }
}
