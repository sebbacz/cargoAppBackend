package be.kdg.programming6.flights.port.out;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.readmodel.FlightOverview;

import java.util.List;
import java.util.Optional;

public interface FlightOverviewPort {
    Optional<FlightOverview> load(FlightId flightId);
    List<FlightOverview> loadAll();
    void save(FlightOverview flightOverview);
    void delete(FlightId flightId);
    void deleteAllFlightOverviews();
}
