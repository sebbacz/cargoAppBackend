package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.common.FlightId;

import java.util.Optional;

public interface CargoLoadPort {
    Optional<FlightLoad> findByFlightId(FlightId flightId);
}
