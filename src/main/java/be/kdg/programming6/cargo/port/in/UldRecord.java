package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.common.AirportCode;

import java.util.Objects;


// the feed only gives the day of the month, core resolves it to a date
public record UldRecord(
        String flightNumber,
        int dayOfMonth,
        AirportCode departureAirport,
        UldCode uldCode,
        Weight weight,
        AirportCode destination
) {
    public UldRecord {
        Objects.requireNonNull(flightNumber);
        Objects.requireNonNull(departureAirport);
        Objects.requireNonNull(uldCode);
        Objects.requireNonNull(weight);
        Objects.requireNonNull(destination);
    }
}
