package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;

// flight history: the event record itself carries its details
public record FlightEventResponse(String type, OffsetDateTime pointInTime, DomainEvent event) {

    public static FlightEventResponse from(DomainEvent event) {
        return new FlightEventResponse(event.getClass().getSimpleName(), event.eventPit(), event);
    }
}
