package be.kdg.programming6.flights.port.in;

public interface RemoveExpiredFlightsUseCase {
    void removeExpiredFlights(RemoveExpiredFlightsCommand command);
}
