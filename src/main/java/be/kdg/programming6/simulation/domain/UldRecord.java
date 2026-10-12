package be.kdg.programming6.simulation.domain;

import java.time.LocalDate;

public record UldRecord(
        String flightNumber,
        LocalDate scheduledDepartureDate,
        String departureAirport,
        String uldCode,
        double weightKg,
        String destination
) {}
