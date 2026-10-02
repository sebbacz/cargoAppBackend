package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// flights adapter/out publishes MVT-EA telegram on this event
public record ETAChanged(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime newETA
) implements DomainEvent {

    public ETAChanged(FlightId flightId, OffsetDateTime newETA) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, newETA);
    }
}
