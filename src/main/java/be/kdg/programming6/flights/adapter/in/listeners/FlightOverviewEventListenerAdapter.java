package be.kdg.programming6.flights.adapter.in.listeners;

import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.common.events.FlightRemovedEvent;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.events.LoadFinalisedEvent;
import be.kdg.programming6.flights.domain.readmodel.FlightChangeType;
import be.kdg.programming6.flights.port.in.ProjectFlightChangeCommand;
import be.kdg.programming6.flights.port.in.ProjectFlightOverviewUseCase;
import be.kdg.programming6.flights.port.in.ProjectFlightScheduledCommand;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// flights listens to its own events to keep the flight overview up to date
@Component
class FlightOverviewEventListenerAdapter {

    private final ProjectFlightOverviewUseCase projectFlightOverviewUseCase;

    FlightOverviewEventListenerAdapter(ProjectFlightOverviewUseCase projectFlightOverviewUseCase) {
        this.projectFlightOverviewUseCase = projectFlightOverviewUseCase;
    }

    @EventListener
    void handleFlightCreatedEvent(FlightCreatedEvent event) {
        projectFlightOverviewUseCase.projectScheduled(new ProjectFlightScheduledCommand(
                event.eventUUID(), event.flightId(), event.arrivalAirport(),
                event.aircraftRegistration(), event.std(), event.sta()));
    }

    @EventListener
    void handleETDChangedEvent(ETDChangedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.ETD_CHANGED, event.newETD()));
    }

    @EventListener
    void handleETAChangedEvent(ETAChangedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.ETA_CHANGED, event.newETA()));
    }

    @EventListener
    void handleLoadFinalisedEvent(LoadFinalisedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.LOAD_FINALISED, null));
    }

    @EventListener
    void handleActualDepartureRecordedEvent(ActualDepartureRecordedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.DEPARTED, event.atd()));
    }

    @EventListener
    void handleActualArrivalRecordedEvent(ActualArrivalRecordedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.LANDED, event.ata()));
    }

    @EventListener
    void handleFlightRemovedEvent(FlightRemovedEvent event) {
        projectFlightOverviewUseCase.projectChange(new ProjectFlightChangeCommand(
                event.eventUUID(), event.flightId(), FlightChangeType.REMOVED, null));
    }
}
