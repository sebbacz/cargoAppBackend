package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// one SSM schedule
public record ScheduleRecord(
        LocalDate periodStart,
        LocalDate periodEnd,
        Set<DayOfWeek> operatingDays,
        LocalTime scheduledDepartureTime,
        LocalTime scheduledArrivalTime,
        String flightNumber,
        AirportCode departureAirport,
        AirportCode arrivalAirport,
        String aircraftRegistration
) {
    //  schedule or a period that ends
    public ScheduleRecord {
        Objects.requireNonNull(periodStart, "Period start must not be null");
        Objects.requireNonNull(periodEnd, "Period end must not be null");
        Objects.requireNonNull(operatingDays, "Operating days must not be null");
        Objects.requireNonNull(scheduledDepartureTime, "Departure time must not be null");
        Objects.requireNonNull(scheduledArrivalTime, "Arrival time must not be null");
        Objects.requireNonNull(flightNumber, "Flight number must not be null");
        Objects.requireNonNull(departureAirport, "Departure airport must not be null");
        Objects.requireNonNull(arrivalAirport, "Arrival airport must not be null");
        Objects.requireNonNull(aircraftRegistration, "Aircraft registration must not be null");
        if (periodEnd.isBefore(periodStart)) {
            throw new IllegalArgumentException("Period end must not be before period start");
        }
        operatingDays = Set.copyOf(operatingDays);
    }

    // landing at or before the departure time means the flight arrives the next day
    public boolean isOvernightFlight() {
        return !scheduledArrivalTime.isAfter(scheduledDepartureTime);
    }

    // every day in the period the flight operates, each one becomes its own flight
    public List<LocalDate> scheduledDatesInPeriod() {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = periodStart;
        while (!current.isAfter(periodEnd)) {
            if (operatingDays.contains(current.getDayOfWeek())) {
                dates.add(current);
            }
            current = current.plusDays(1);
        }
        return List.copyOf(dates);
    }

    // a flight is identified by its number, departure date and departure airport
    public FlightId toFlightIdFor(LocalDate date) {
        return new FlightId(flightNumber, date, departureAirport);
    }
}
