package be.kdg.programming6.flights.adapter.out;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

record FlmMessage(
        UUID messageId,
        OffsetDateTime producedAt,
        String version,
        String flightNumber,
        LocalDate scheduledDepartureDate,
        OffsetDateTime std,
        OffsetDateTime sta,
        String departureAirport,
        String arrivalAirport
) {}
