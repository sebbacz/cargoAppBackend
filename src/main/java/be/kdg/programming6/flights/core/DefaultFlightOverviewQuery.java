package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.readmodel.FlightOverview;
import be.kdg.programming6.flights.port.in.FlightOverviewQuery;
import be.kdg.programming6.flights.port.out.FlightOverviewPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class DefaultFlightOverviewQuery implements FlightOverviewQuery {

    private final FlightOverviewPort flightOverviewPort;

    DefaultFlightOverviewQuery(FlightOverviewPort flightOverviewPort) {
        this.flightOverviewPort = flightOverviewPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlightOverview> listFlights() {
        return flightOverviewPort.loadAll();
    }
}
