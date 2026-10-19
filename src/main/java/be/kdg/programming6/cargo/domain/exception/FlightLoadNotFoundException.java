package be.kdg.programming6.cargo.domain.exception;

import be.kdg.programming6.common.FlightId;

public class FlightLoadNotFoundException extends RuntimeException {
    public FlightLoadNotFoundException(FlightId flightId) {
        super("Flight load not found: " + flightId);
    }
}
