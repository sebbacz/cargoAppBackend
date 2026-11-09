package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.readmodel.FlightOverview;

import java.time.OffsetDateTime;

// one line of the flight list and the delays themselves are on the single flight
public record FlightOverviewResponse(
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
        boolean loadFinalised) {

    public static FlightOverviewResponse from(FlightOverview overview) {
        return new FlightOverviewResponse(
                overview.flightId().flightNumber(),
                overview.flightId().scheduledDepartureDate().toString(),
                overview.flightId().departureAirport().code(),
                overview.arrivalAirport().code(),
                overview.aircraftRegistration(),
                overview.state().name(),
                overview.std().toString(),
                overview.sta().toString(),
                overview.etd().toString(),
                overview.eta().toString(),
                text(overview.atd()),
                text(overview.ata()),
                overview.loadFinalised());
    }

    private static String text(OffsetDateTime time) {
        return time != null ? time.toString() : null;
    }
}
