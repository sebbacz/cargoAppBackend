package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record ActualDepartureRecordedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        String aircraftRegistration,
        OffsetDateTime atd
) implements DomainEvent {

    public ActualDepartureRecordedEvent(FlightId flightId, String aircraftRegistration, OffsetDateTime atd) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, aircraftRegistration, atd);
    }
}
