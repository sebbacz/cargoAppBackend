package be.kdg.programming6.simulation.adapter.in.rest;

record UldRequest(
        String flightNumber,
        String scheduledDepartureDate,
        String departureAirport,
        String uldCode,
        double weightKg,
        String destination
) {}
