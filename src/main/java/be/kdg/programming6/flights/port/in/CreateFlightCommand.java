package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.util.Objects;

public record CreateFlightCommand(
        FlightId flightId,
        OffsetDateTime std,
        OffsetDateTime sta,
        AirportCode arrivalAirport,
        String aircraftRegistration
) {
    public CreateFlightCommand {
        Objects.requireNonNull(flightId, "flightId must not be null");
        Objects.requireNonNull(std, "std must not be null");
        Objects.requireNonNull(sta, "sta must not be null");
        Objects.requireNonNull(arrivalAirport, "arrivalAirport must not be null");
        Objects.requireNonNull(aircraftRegistration, "aircraftRegistration must not be null");
        if (sta.isBefore(std)) throw new IllegalArgumentException("STA must not be before STD");
    }
}
