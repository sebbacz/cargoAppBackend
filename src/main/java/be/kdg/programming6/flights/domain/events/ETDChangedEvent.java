package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record ETDChangedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        String aircraftRegistration,
        OffsetDateTime newETD
) implements DomainEvent {

    public ETDChangedEvent(FlightId flightId, String aircraftRegistration, OffsetDateTime newETD) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, aircraftRegistration, newETD);
    }
}
