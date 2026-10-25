package be.kdg.programming6.flights.domain.exception;

// an aircraft cannot land before it left
public class ArrivalBeforeDepartureException extends RuntimeException {
    public ArrivalBeforeDepartureException() {
        super("Arrival time cannot be before departure time");
    }
}
