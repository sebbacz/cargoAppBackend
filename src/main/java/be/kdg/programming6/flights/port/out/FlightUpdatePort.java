package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.flights.domain.Flight;

// writes fan out to all adapters
public interface FlightUpdatePort {
    void update(Flight flight);
}
