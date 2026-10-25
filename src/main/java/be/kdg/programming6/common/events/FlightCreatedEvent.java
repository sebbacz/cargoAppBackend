package be.kdg.programming6.common.events;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

// published by flights BC -> by cargo BC to create a matching FlightLoad
public record FlightCreatedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime std,
        OffsetDateTime sta,
        AirportCode arrivalAirport,
        String aircraftRegistration
) implements DomainEvent {

    public FlightCreatedEvent(FlightId flightId, OffsetDateTime std, OffsetDateTime sta,
                              AirportCode arrivalAirport, String aircraftRegistration) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(),
                flightId, std, sta, arrivalAirport, aircraftRegistration);
    }
}
