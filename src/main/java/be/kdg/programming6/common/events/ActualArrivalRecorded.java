package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// flights adapter/out publishes MVT-AA telegram on this event
public record ActualArrivalRecorded(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime ata
) implements DomainEvent {

    public ActualArrivalRecorded(FlightId flightId, OffsetDateTime ata) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, ata);
    }
}
