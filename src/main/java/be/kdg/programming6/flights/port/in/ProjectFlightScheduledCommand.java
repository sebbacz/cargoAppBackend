package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public record ProjectFlightScheduledCommand(UUID eventId, FlightId flightId, AirportCode arrivalAirport,
                                            String aircraftRegistration, OffsetDateTime std, OffsetDateTime sta) {
    public ProjectFlightScheduledCommand {
        Objects.requireNonNull(eventId, "Event ID must not be null");
        Objects.requireNonNull(flightId, "Flight ID must not be null");
        Objects.requireNonNull(arrivalAirport, "Arrival airport must not be null");
        Objects.requireNonNull(aircraftRegistration, "Aircraft registration must not be null");
        Objects.requireNonNull(std, "STD must not be null");
        Objects.requireNonNull(sta, "STA must not be null");
    }
}
