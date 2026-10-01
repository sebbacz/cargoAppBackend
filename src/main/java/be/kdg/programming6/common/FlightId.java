package be.kdg.programming6.common;

import java.time.LocalDate;
import java.util.Objects;

// date is immutable even when delays push departure past midnight
public record FlightId(String flightNumber, LocalDate scheduledDepartureDate, AirportCode departureAirport) {

    public FlightId {
        Objects.requireNonNull(flightNumber, "Flight number must not be null");
        Objects.requireNonNull(scheduledDepartureDate, "Scheduled departure date must not be null");
        Objects.requireNonNull(departureAirport, "Departure airport must not be null");
        if (flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number must not be blank");
        }
    }

    @Override
    public String toString() {
        return flightNumber + "/" + scheduledDepartureDate + "/" + departureAirport;
    }
}
