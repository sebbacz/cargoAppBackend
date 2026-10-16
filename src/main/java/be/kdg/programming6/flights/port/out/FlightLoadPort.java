package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.Flight;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightLoadPort {
    Optional<Flight> findById(FlightId id);
    boolean existsById(FlightId id);
    List<Flight> findAll();
    List<Flight> findAllScheduledBefore(LocalDate cutoff);
}
