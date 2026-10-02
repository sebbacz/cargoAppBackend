package be.kdg.programming6.common.events;

import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// consumed by: flights (marks loadFinalised), cargo adapter/out (publishes CPM)
public record LoadDeclaredFinal(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        List<PlacedUldInfo> placedUlds
) implements DomainEvent {

    public LoadDeclaredFinal(FlightId flightId, List<PlacedUldInfo> placedUlds) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, List.copyOf(placedUlds));
    }
}
