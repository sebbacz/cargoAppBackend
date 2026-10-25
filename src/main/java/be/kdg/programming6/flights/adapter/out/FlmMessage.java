package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.events.FlightCreatedEvent;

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
) {


    static FlmMessage from(FlightCreatedEvent event) {
        return new FlmMessage(
                event.eventUUID(),
                event.eventPit(),
                "1.0",
                event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate(),
                event.std(),
                event.sta(),
                event.flightId().departureAirport().code(),
                event.arrivalAirport().code());
    }
}
