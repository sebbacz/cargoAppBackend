package be.kdg.programming6.cargo.domain.events;

import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;


public record PositionAssigned(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        UldCode uldCode,
        Position position
) implements DomainEvent {

    public PositionAssigned(FlightId flightId, UldCode uldCode, Position position) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, uldCode, position);
    }
}
