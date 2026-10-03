package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.LocalDate;
import java.util.Objects;


public record UldRecord(
        String flightNumber,
        LocalDate scheduledDepartureDate,
        AirportCode departureAirport,
        UldCode uldCode,
        Weight weight,
        AirportCode destination
) {
    public UldRecord {
        Objects.requireNonNull(flightNumber);
        Objects.requireNonNull(scheduledDepartureDate);
        Objects.requireNonNull(departureAirport);
        Objects.requireNonNull(uldCode);
        Objects.requireNonNull(weight);
        Objects.requireNonNull(destination);
    }

    public FlightId flightId() {
        return new FlightId(flightNumber, scheduledDepartureDate, departureAirport);
    }
}
