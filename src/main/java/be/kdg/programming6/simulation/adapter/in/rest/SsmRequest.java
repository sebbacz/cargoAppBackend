package be.kdg.programming6.simulation.adapter.in.rest;

import java.util.List;

record SsmRequest(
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
