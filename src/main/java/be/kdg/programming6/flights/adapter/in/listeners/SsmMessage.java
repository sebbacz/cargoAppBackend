package be.kdg.programming6.flights.adapter.in.listeners;

import java.util.List;

record SsmMessage(
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        String periodStart,
        String periodEnd,
        List<String> operatingDays,
        String scheduledDepartureTime,
        String scheduledArrivalTime,
        String aircraftRegistration
) {}
