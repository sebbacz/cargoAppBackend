package be.kdg.programming6.flights.port.in;

public interface CreateFlightUseCase {
    // returns false for duplicates
    boolean createIfAbsent(CreateFlightCommand command);
}
