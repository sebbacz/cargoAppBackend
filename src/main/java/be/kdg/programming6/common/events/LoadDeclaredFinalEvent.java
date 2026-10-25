package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

// published by cargo BC _> by flights BC to mark loadFinalised on the Flight
public record LoadDeclaredFinalEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        List<PlacedUldInfo> placedUlds
) implements DomainEvent {

    public LoadDeclaredFinalEvent(FlightId flightId, List<PlacedUldInfo> placedUlds) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, List.copyOf(placedUlds));
    }
}
