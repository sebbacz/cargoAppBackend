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
                load.getFlightId().flightNumber(),
                load.getFlightId().scheduledDepartureDate().toString(),
                load.getFlightId().departureAirport().code(),
                load.getFlightDestination().code(),
                load.isFinalised(),
                load.getBookings().stream().map(UldBookingResponse::from).toList(),
                FloorPlanResponse.from(load.getFloorPlan()));
    }
}
