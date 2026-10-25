package be.kdg.programming6.cargo.domain.events;

import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record PositionAssignedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        UldCode uldCode,
        Position position
) implements DomainEvent {

    public PositionAssignedEvent(FlightId flightId, UldCode uldCode, Position position) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, uldCode, position);
    }
}
