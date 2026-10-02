package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// flights adapter/out publishes MVT-ED telegram on this event
public record ETDChanged(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime newETD
) implements DomainEvent {

    public ETDChanged(FlightId flightId, OffsetDateTime newETD) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, newETD);
    }
}
