package be.kdg.programming6.flights.domain.readmodel;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.FlightState;

import java.time.OffsetDateTime;
import java.util.Objects;

//  one row per flight, for the flight list
public record FlightOverview(
        FlightId flightId,
        AirportCode arrivalAirport,
        String aircraftRegistration,
        FlightState state,
        OffsetDateTime std,
        OffsetDateTime sta,
        OffsetDateTime etd,
        OffsetDateTime eta,
        OffsetDateTime atd,
        OffsetDateTime ata,
        boolean loadFinalised
) {
    public FlightOverview {
        Objects.requireNonNull(flightId, "Flight id must not be null");
        Objects.requireNonNull(arrivalAirport, "Arrival airport must not be null");
        Objects.requireNonNull(aircraftRegistration, "Aircraft registration must not be null");
        Objects.requireNonNull(state, "State must not be null");
        Objects.requireNonNull(std, "STD must not be null");
        Objects.requireNonNull(sta, "STA must not be null");
        Objects.requireNonNull(etd, "ETD must not be null");
        Objects.requireNonNull(eta, "ETA must not be null");
    }

    // a new flight has no delays yet, so its estimates are its scheduled times
    public static FlightOverview scheduled(FlightId flightId, AirportCode arrivalAirport, String aircraftRegistration,
                                           OffsetDateTime std, OffsetDateTime sta) {
        return new FlightOverview(flightId, arrivalAirport, aircraftRegistration, FlightState.SCHEDULED,
                std, sta, std, sta, null, null, false);
    }

    // the overview after one change
    //  removed flight has no overview left
    public FlightOverview with(FlightChangeType type, OffsetDateTime time) {
        return switch (type) {
            case ETD_CHANGED -> new FlightOverview(flightId, arrivalAirport, aircraftRegistration, state,
                    std, sta, time, eta, atd, ata, loadFinalised);
            case ETA_CHANGED -> new FlightOverview(flightId, arrivalAirport, aircraftRegistration, state,
                    std, sta, etd, time, atd, ata, loadFinalised);
            case LOAD_FINALISED -> new FlightOverview(flightId, arrivalAirport, aircraftRegistration, state,
                    std, sta, etd, eta, atd, ata, true);
            case DEPARTED -> new FlightOverview(flightId, arrivalAirport, aircraftRegistration, FlightState.DEPARTED,
                    std, sta, etd, eta, time, ata, loadFinalised);
            case LANDED -> new FlightOverview(flightId, arrivalAirport, aircraftRegistration, FlightState.LANDED,
                    std, sta, etd, eta, atd, time, loadFinalised);
            case REMOVED -> throw new IllegalStateException("a removed flight has no overview to change");
        };
    }
}
