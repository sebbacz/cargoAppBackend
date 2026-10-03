package be.kdg.programming6.cargo.domain.events;

import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;


public record UldBooked(
        LocalDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        UldCode uldCode,
        Weight weight,
        AirportCode destination
) implements DomainEvent {

    public UldBooked(FlightId flightId, UldCode uldCode, Weight weight, AirportCode destination) {
        this(LocalDateTime.now(), UUID.randomUUID(), flightId, uldCode, weight, destination);
    }
}
