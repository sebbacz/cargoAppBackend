package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.cargo.domain.FlightLoad;

// use cases inject List<CargoUpdatePort>; writes fan out to all adapters (persist + publish domain events)
public interface CargoUpdatePort {
    void update(FlightLoad flightLoad);
}
