package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.util.UUID;

//  publishes MVT-AD telegram on this event
public record ActualDepartureRecorded(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime atd
) implements DomainEvent {

    public ActualDepartureRecorded(FlightId flightId, OffsetDateTime atd) {
        this(OffsetDateTime.now(), UUID.randomUUID(), flightId, atd);
    }
}
