package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.readmodel.FlightChangeType;
import be.kdg.programming6.flights.domain.readmodel.FlightOverview;
import be.kdg.programming6.flights.port.in.ProjectFlightChangeCommand;
import be.kdg.programming6.flights.port.in.ProjectFlightScheduledCommand;
import be.kdg.programming6.flights.port.out.FlightOverviewPort;
import be.kdg.programming6.flights.port.out.ProjectedEventPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
class FlightOverviewProjection {

    private static final Logger logger = LoggerFactory.getLogger(FlightOverviewProjection.class);

    private final FlightOverviewPort flightOverviewPort;
    private final ProjectedEventPort projectedEventPort;

    FlightOverviewProjection(FlightOverviewPort flightOverviewPort, ProjectedEventPort projectedEventPort) {
        this.flightOverviewPort = flightOverviewPort;
        this.projectedEventPort = projectedEventPort;
    }

    void project(ProjectFlightScheduledCommand command) {
        if (projectedEventPort.isProjected(command.eventId())) {
            logger.info("Event {} already projected, ignored", command.eventId());
            return;
        }
        flightOverviewPort.save(FlightOverview.scheduled(command.flightId(), command.arrivalAirport(),
                command.aircraftRegistration(), command.std(), command.sta()));
        projectedEventPort.markProjected(command.eventId());
    }

    void project(ProjectFlightChangeCommand command) {
        if (projectedEventPort.isProjected(command.eventId())) {
            logger.info("Event {} already projected, ignored", command.eventId());
            return;
        }
        if (command.type() == FlightChangeType.REMOVED) {
            flightOverviewPort.delete(command.flightId());
        } else {
            flightOverviewPort.load(command.flightId()).ifPresentOrElse(
                    overview -> flightOverviewPort.save(overview.with(command.type(), command.time())),
                    () -> logger.warn("No overview for flight {}, rebuild the flight overviews", command.flightId()));
        }
        projectedEventPort.markProjected(command.eventId());
    }
}
