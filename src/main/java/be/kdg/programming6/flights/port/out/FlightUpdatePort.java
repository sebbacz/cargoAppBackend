package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.Flight;

// writes fan out to all adapters
public interface FlightUpdatePort {
    void update(Flight flight);
    void delete(FlightId id);
}
