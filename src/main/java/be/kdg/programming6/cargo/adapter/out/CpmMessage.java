package be.kdg.programming6.cargo.adapter.out;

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
    record PlacedUld(String uldCode, String position, double weightKg, String destination) {}
}
