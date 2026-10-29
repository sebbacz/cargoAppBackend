package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.DelayCode;
import be.kdg.programming6.flights.domain.DelayId;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record DelayChangedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        DelayId delayId,
        DelayCode code,
        int minutes,
        String description
) implements DomainEvent {

    public DelayChangedEvent(FlightId flightId, DelayId delayId, DelayCode code, int minutes, String description) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, delayId, code, minutes, description);
    }
}
