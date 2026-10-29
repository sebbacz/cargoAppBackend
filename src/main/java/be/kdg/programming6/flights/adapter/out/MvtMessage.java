package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;

import java.time.OffsetDateTime;
import java.util.UUID;

record MvtMessage(
        UUID messageId,
        OffsetDateTime producedAt,
        String version,
        String flightNumber,
        String telegram
) {


    // the flight number is repeated outside the telegram so partners can find the flight without parsing it
    static MvtMessage from(DomainEvent event, FlightId flightId, String telegram) {
        return new MvtMessage(event.eventUUID(), event.eventPit(), "1.0", flightId.flightNumber(), telegram);
    }
}
