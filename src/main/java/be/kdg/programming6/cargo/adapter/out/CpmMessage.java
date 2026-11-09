package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

record CpmMessage(
        UUID messageId,
        OffsetDateTime producedAt,
        String version,
        String flightNumber,
        LocalDate scheduledDepartureDate,
        String departureAirport,
        List<PlacedUld> placements
) {
    record PlacedUld(String uldCode, String position, BigDecimal weightKg, String destination) {}

    // the id and moment come from the event, so a resend keeps the same message id
    static CpmMessage from(LoadDeclaredFinalEvent event) {
        List<PlacedUld> placements = event.placedUlds().stream()
                .map(uld -> new PlacedUld(
                        uld.uldCode(),
                        uld.positionCode(),
                        uld.weightKg(),
                        uld.destination().code()))
                .toList();
        return new CpmMessage(
                event.eventUUID(),
                event.eventPit(),
                "1.0",
                event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate(),
                event.flightId().departureAirport().code(),
                placements);
    }
}
