package be.kdg.programming6.simulation.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public record SsmRecord(
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        LocalDate periodStart,
        LocalDate periodEnd,
        Set<DayOfWeek> operatingDays,
        LocalTime scheduledDepartureTime,
        LocalTime scheduledArrivalTime,
        String aircraftRegistration
) {}
