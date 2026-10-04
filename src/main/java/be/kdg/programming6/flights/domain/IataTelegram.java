package be.kdg.programming6.flights.domain;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;



// cargo, and crew scheduling whenever a flight's estimated or actual times change.
public class IataTelegram {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("dd");
    // IATA times are always UTC
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HHmm");

    private IataTelegram() {}

    public static String estimatedDeparture(FlightId flightId, String aircraftRegistration, OffsetDateTime etd) {
        return build(flightId, aircraftRegistration, flightId.departureAirport(), "ED", etd);
    }

    public static String estimatedArrival(FlightId flightId, String aircraftRegistration,
                                          AirportCode arrivalAirport, OffsetDateTime eta) {
        return build(flightId, aircraftRegistration, arrivalAirport, "EA", eta);
    }

    public static String actualDeparture(FlightId flightId, String aircraftRegistration, OffsetDateTime atd) {
        return build(flightId, aircraftRegistration, flightId.departureAirport(), "AD", atd);
    }

    public static String actualArrival(FlightId flightId, String aircraftRegistration,
                                       AirportCode arrivalAirport, OffsetDateTime ata) {
        return build(flightId, aircraftRegistration, arrivalAirport, "AA", ata);
    }

    private static String build(FlightId flightId, String aircraftRegistration,
                                AirportCode airport, String typeCode, OffsetDateTime time) {
        // Line 2 uses scheduled departure day (not actual), because it identifies the flight, not the event.
        String line2 = "%s/%s.%s.%s".formatted(
                flightId.flightNumber(),
                DAY_FMT.format(flightId.scheduledDepartureDate()),
                aircraftRegistration,
                airport.code());
        String line3 = typeCode + TIME_FMT.format(time);
        return "MVT\n" + line2 + "\n" + line3;
    }
}
