package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.flights.domain.readmodel.FlightOverview;

import java.util.List;

public interface FlightOverviewQuery {
    // reads the read model only, the flights themselves are never replayed
    List<FlightOverview> listFlights();
}
