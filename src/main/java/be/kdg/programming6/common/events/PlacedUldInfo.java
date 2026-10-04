package be.kdg.programming6.common.events;

import be.kdg.programming6.common.AirportCode;

import java.math.BigDecimal;

// avoids exposing cargo's UldBooking type in the shared event contract
public record PlacedUldInfo(
        String uldCode,
        String positionCode,
        BigDecimal weightKg,
        AirportCode destination
) {}
