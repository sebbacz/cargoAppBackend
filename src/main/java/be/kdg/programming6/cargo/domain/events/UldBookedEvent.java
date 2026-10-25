package be.kdg.programming6.cargo.domain.events;

import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record UldBookedEvent(
        OffsetDateTime eventPit,
        UUID eventUUID,
        FlightId flightId,
        UldCode uldCode,
        Weight weight,
        AirportCode destination
) implements DomainEvent {

    public UldBookedEvent(FlightId flightId, UldCode uldCode, Weight weight, AirportCode destination) {
        this(OffsetDateTime.now(ZoneOffset.UTC), UUID.randomUUID(), flightId, uldCode, weight, destination);
    }
}
