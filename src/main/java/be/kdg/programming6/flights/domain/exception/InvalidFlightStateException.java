package be.kdg.programming6.flights.domain.exception;

public class InvalidFlightStateException extends RuntimeException {
    public InvalidFlightStateException(String message) {
        super(message);
    }
}
