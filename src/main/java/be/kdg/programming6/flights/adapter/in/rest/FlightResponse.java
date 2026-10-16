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
                flight.id().flightNumber(),
                flight.id().scheduledDepartureDate().toString(),
                flight.id().departureAirport().code(),
                flight.arrivalAirport().code(),
                flight.aircraftRegistration(),
                flight.state().name(),
                flight.std().toString(),
                flight.sta().toString(),
                flight.calculateETD().toString(),
                flight.calculateETA().toString(),
                flight.atd() != null ? flight.atd().toString() : null,
                flight.ata() != null ? flight.ata().toString() : null,
                flight.isLoadFinalised(),
                flight.allDelays().stream().map(DelayResponse::from).toList());
    }
}
