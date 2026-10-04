package be.kdg.programming6.common.events;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.UUID;

// published by flights BC, consumed by cargo BC to create a matching FlightLoad
public record FlightCreated(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        OffsetDateTime std,
        OffsetDateTime sta,
        AirportCode arrivalAirport,
        String aircraftRegistration
) implements DomainEvent {

    public FlightCreated(FlightId flightId, OffsetDateTime std, OffsetDateTime sta,
                         AirportCode arrivalAirport, String aircraftRegistration) {
        this(OffsetDateTime.now(), UUID.randomUUID(),
                flightId, std, sta, arrivalAirport, aircraftRegistration);
    }
}
