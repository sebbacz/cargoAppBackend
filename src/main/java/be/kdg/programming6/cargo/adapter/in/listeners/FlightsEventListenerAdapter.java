package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.port.in.CreateFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.CreateFlightLoadUseCase;
import be.kdg.programming6.cargo.port.in.RemoveFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.RemoveFlightLoadUseCase;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.common.events.FlightRemovedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class FlightsEventListenerAdapter {

    private final CreateFlightLoadUseCase createFlightLoadUseCase;
    private final RemoveFlightLoadUseCase removeFlightLoadUseCase;

    FlightsEventListenerAdapter(CreateFlightLoadUseCase createFlightLoadUseCase,
                                RemoveFlightLoadUseCase removeFlightLoadUseCase) {
        this.createFlightLoadUseCase = createFlightLoadUseCase;
        this.removeFlightLoadUseCase = removeFlightLoadUseCase;
    }

    // a flight announced by the flights module gets an empty load in cargo
    @ApplicationModuleListener
    void handleFlightCreatedEvent(FlightCreatedEvent event) {
        createFlightLoadUseCase.create(new CreateFlightLoadCommand(event.flightId(), event.arrivalAirport()));
    }

    // a flight removed after its retention period takes its load with it
    @ApplicationModuleListener
    void handleFlightRemovedEvent(FlightRemovedEvent event) {
        removeFlightLoadUseCase.remove(new RemoveFlightLoadCommand(event.flightId()));
    }
}
