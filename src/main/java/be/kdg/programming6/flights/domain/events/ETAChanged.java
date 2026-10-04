package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.util.UUID;


public record ETAChanged(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime newETA
) implements DomainEvent {


    //ETA
    public ETAChanged(FlightId flightId, OffsetDateTime newETA) {
        this(OffsetDateTime.now(), UUID.randomUUID(), flightId, newETA);
    }
}
