package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

// published by cargo BC, consumed by flights BC to mark loadFinalised on the Flight
public record LoadDeclaredFinal(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        List<PlacedUldInfo> placedUlds
) implements DomainEvent {

    public LoadDeclaredFinal(FlightId flightId, List<PlacedUldInfo> placedUlds) {
        this(OffsetDateTime.now(), UUID.randomUUID(), flightId, List.copyOf(placedUlds));
    }
}
