package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.cargo.domain.FlightLoad;


public interface CargoUpdatePort {
    void update(FlightLoad flightLoad);
}
