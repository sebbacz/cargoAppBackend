package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// consumed by messaging to publish MVT-AA telegram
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
