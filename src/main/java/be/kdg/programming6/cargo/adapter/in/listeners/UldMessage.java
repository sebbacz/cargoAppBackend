package be.kdg.programming6.cargo.adapter.in.listeners;

record UldMessage(
        String flightNumber,
        int dayOfMonth,
        String departureAirport,
        String uldCode,
        double weightKg,
        String destination
) {}
