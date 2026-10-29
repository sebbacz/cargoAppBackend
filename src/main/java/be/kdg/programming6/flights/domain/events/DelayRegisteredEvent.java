package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.DelayCode;
import be.kdg.programming6.flights.domain.DelayId;
import be.kdg.programming6.flights.domain.DelayType;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record DelayRegisteredEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        DelayId delayId,
        DelayType type,
        DelayCode code,
        int minutes,
        String description
) implements DomainEvent {

    public DelayRegisteredEvent(FlightId flightId, DelayId delayId, DelayType type,
                                DelayCode code, int minutes, String description) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, delayId, type, code, minutes, description);
    }
}
