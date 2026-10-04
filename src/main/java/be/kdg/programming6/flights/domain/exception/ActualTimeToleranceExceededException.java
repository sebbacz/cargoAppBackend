package be.kdg.programming6.flights.domain.exception;

public class ActualTimeToleranceExceededException extends RuntimeException {
    public ActualTimeToleranceExceededException(String message) {
        super(message);
    }
}
