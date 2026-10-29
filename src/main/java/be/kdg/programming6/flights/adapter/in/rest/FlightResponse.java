package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.Flight;

import java.util.List;

public record FlightResponse(
        String flightNumber,
        String scheduledDepartureDate,
        String departureAirport,
        String arrivalAirport,
        String aircraftRegistration,
        String state,
        String std,
        String sta,
        String etd,
        String eta,
        String atd,
        String ata,
        boolean loadFinalised,
        List<DelayResponse> delays) {

    public static FlightResponse from(Flight flight) {
        return new FlightResponse(
                flight.getId().flightNumber(),
                flight.getId().scheduledDepartureDate().toString(),
                flight.getId().departureAirport().code(),
                flight.getArrivalAirport().code(),
                flight.getAircraftRegistration(),
                flight.getState().name(),
                flight.getStd().toString(),
                flight.getSta().toString(),
                flight.calculateETD().toString(),
                flight.calculateETA().toString(),
                flight.getAtd() != null ? flight.getAtd().toString() : null,
                flight.getAta() != null ? flight.getAta().toString() : null,
                flight.isLoadFinalised(),
                flight.getAllDelays().stream().map(DelayResponse::from).toList());
    }
}
