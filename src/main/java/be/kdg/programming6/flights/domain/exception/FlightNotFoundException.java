package be.kdg.programming6.flights.domain.exception;

import be.kdg.programming6.common.FlightId;

public class FlightNotFoundException extends RuntimeException {
    public FlightNotFoundException(FlightId flightId) {
        super("Flight not found: " + flightId);
    }
}
