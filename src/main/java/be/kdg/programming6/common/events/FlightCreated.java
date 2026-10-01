package be.kdg.programming6.common.events;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

// triggers FlightLoad creation in the cargo module
public record FlightCreated(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime std,
        OffsetDateTime sta,
        AirportCode departureAirport,
        AirportCode arrivalAirport,
        String aircraftRegistration
) implements DomainEvent {

    public FlightCreated(FlightId flightId, OffsetDateTime std, OffsetDateTime sta,
                         AirportCode departureAirport, AirportCode arrivalAirport,
                         String aircraftRegistration) {
        this(LocalDateTime.now(), UUID.randomUUID(),
                flightId, std, sta, departureAirport, arrivalAirport, aircraftRegistration);
    }
}
