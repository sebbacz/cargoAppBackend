package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.flights.domain.FlightPolicy;

public interface FlightPolicyUpdatePort {
    void save(FlightPolicy policy);
}
