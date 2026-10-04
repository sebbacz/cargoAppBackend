package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.util.UUID;

// flights-internal event
public record ETDChanged(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime newETD
) implements DomainEvent {



    //ETD
    public ETDChanged(FlightId flightId, OffsetDateTime newETD) {
        this(OffsetDateTime.now(), UUID.randomUUID(), flightId, newETD);
    }
}
