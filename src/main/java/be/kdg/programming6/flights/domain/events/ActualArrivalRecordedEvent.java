package be.kdg.programming6.flights.domain.events;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record ActualArrivalRecordedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        String aircraftRegistration,
        AirportCode arrivalAirport,
        OffsetDateTime ata
) implements DomainEvent {

    public ActualArrivalRecordedEvent(FlightId flightId, String aircraftRegistration,
                                      AirportCode arrivalAirport, OffsetDateTime ata) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, aircraftRegistration, arrivalAirport, ata);
    }
}
