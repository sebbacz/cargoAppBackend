package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.FlightLoad;

import java.util.List;

public record FlightLoadResponse(
        String flightNumber,
        String scheduledDepartureDate,
        String departureAirport,
        String destination,
        boolean finalised,
        List<UldBookingResponse> bookings,
        FloorPlanResponse floorPlan) {

    public static FlightLoadResponse from(FlightLoad load) {
        return new FlightLoadResponse(
                load.flightId().flightNumber(),
                load.flightId().scheduledDepartureDate().toString(),
                load.flightId().departureAirport().code(),
                load.flightDestination().code(),
                load.isFinalised(),
                load.bookings().stream().map(UldBookingResponse::from).toList(),
                FloorPlanResponse.from(load.floorPlan()));
    }
}
