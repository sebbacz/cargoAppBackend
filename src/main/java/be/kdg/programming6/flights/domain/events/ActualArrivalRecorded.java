package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.util.UUID;

// flights-internal event
public record ActualArrivalRecorded(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime ata
) implements DomainEvent {

    public ActualArrivalRecorded(FlightId flightId, OffsetDateTime ata) {
        this(OffsetDateTime.now(), UUID.randomUUID(), flightId, ata);
    }
}
