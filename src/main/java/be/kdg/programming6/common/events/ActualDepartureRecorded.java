package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// flights adapter/out publishes MVT-AD telegram on this event
public record ActualDepartureRecorded(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime atd
) implements DomainEvent {

    public ActualDepartureRecorded(FlightId flightId, OffsetDateTime atd) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, atd);
    }
}
