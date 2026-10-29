package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.DelayId;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record DelayRemovedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        DelayId delayId
) implements DomainEvent {

    public DelayRemovedEvent(FlightId flightId, DelayId delayId) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, delayId);
    }
}
