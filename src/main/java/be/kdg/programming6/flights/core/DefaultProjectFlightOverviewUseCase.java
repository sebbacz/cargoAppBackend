package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.port.in.ProjectFlightChangeCommand;
import be.kdg.programming6.flights.port.in.ProjectFlightOverviewUseCase;
import be.kdg.programming6.flights.port.in.ProjectFlightScheduledCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DefaultProjectFlightOverviewUseCase implements ProjectFlightOverviewUseCase {

    private final FlightOverviewProjection flightOverviewProjection;

    DefaultProjectFlightOverviewUseCase(FlightOverviewProjection flightOverviewProjection) {
        this.flightOverviewProjection = flightOverviewProjection;
    }

    @Override
    @Transactional
    public void projectScheduled(ProjectFlightScheduledCommand command) {
        flightOverviewProjection.project(command);
    }

    @Override
    @Transactional
    public void projectChange(ProjectFlightChangeCommand command) {
        flightOverviewProjection.project(command);
    }
}
