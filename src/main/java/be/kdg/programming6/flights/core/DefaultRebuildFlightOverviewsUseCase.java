package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.events.LoadFinalisedEvent;
import be.kdg.programming6.flights.domain.readmodel.FlightChangeType;
import be.kdg.programming6.flights.port.in.ProjectFlightChangeCommand;
import be.kdg.programming6.flights.port.in.ProjectFlightScheduledCommand;
import be.kdg.programming6.flights.port.in.RebuildFlightOverviewsUseCase;
import be.kdg.programming6.flights.port.out.FlightHistoryPort;
import be.kdg.programming6.flights.port.out.FlightOverviewPort;
import be.kdg.programming6.flights.port.out.ProjectedEventPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DefaultRebuildFlightOverviewsUseCase implements RebuildFlightOverviewsUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultRebuildFlightOverviewsUseCase.class);

    private final FlightHistoryPort flightHistoryPort;
    private final FlightOverviewPort flightOverviewPort;
    private final ProjectedEventPort projectedEventPort;
    private final FlightOverviewProjection flightOverviewProjection;

    DefaultRebuildFlightOverviewsUseCase(FlightHistoryPort flightHistoryPort, FlightOverviewPort flightOverviewPort,
                                         ProjectedEventPort projectedEventPort,
                                         FlightOverviewProjection flightOverviewProjection) {
        this.flightHistoryPort = flightHistoryPort;
        this.flightOverviewPort = flightOverviewPort;
        this.projectedEventPort = projectedEventPort;
        this.flightOverviewProjection = flightOverviewProjection;
    }

    // throws the read model away and replays every stored event into it
    @Override
    @Transactional
    public void rebuildFlightOverviews() {
        flightOverviewPort.deleteAllFlightOverviews();
        projectedEventPort.forgetAllProjectedEvents();
        int replayed = 0;
        for (var event : flightHistoryPort.loadAllEvents()) {
            switch (event) {
                case FlightCreatedEvent created -> flightOverviewProjection.project(new ProjectFlightScheduledCommand(
                        created.eventUUID(), created.flightId(), created.arrivalAirport(),
                        created.aircraftRegistration(), created.std(), created.sta()));
                case ETDChangedEvent etdChanged -> flightOverviewProjection.project(new ProjectFlightChangeCommand(
                        etdChanged.eventUUID(), etdChanged.flightId(), FlightChangeType.ETD_CHANGED, etdChanged.newETD()));
                case ETAChangedEvent etaChanged -> flightOverviewProjection.project(new ProjectFlightChangeCommand(
                        etaChanged.eventUUID(), etaChanged.flightId(), FlightChangeType.ETA_CHANGED, etaChanged.newETA()));
                case LoadFinalisedEvent finalised -> flightOverviewProjection.project(new ProjectFlightChangeCommand(
                        finalised.eventUUID(), finalised.flightId(), FlightChangeType.LOAD_FINALISED, null));
                case ActualDepartureRecordedEvent departed -> flightOverviewProjection.project(new ProjectFlightChangeCommand(
                        departed.eventUUID(), departed.flightId(), FlightChangeType.DEPARTED, departed.atd()));
                case ActualArrivalRecordedEvent arrived -> flightOverviewProjection.project(new ProjectFlightChangeCommand(
                        arrived.eventUUID(), arrived.flightId(), FlightChangeType.LANDED, arrived.ata()));

                default -> {
                    continue;
                }
            }
            replayed++;
        }
        logger.info("flight overviews rebuilt from {} stored events", replayed);
    }
}
