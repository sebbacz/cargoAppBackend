package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.port.in.CreateFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.CreateFlightLoadUseCase;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class FlightsEventListenerAdapter {

    private final CreateFlightLoadUseCase createFlightLoadUseCase;

    FlightsEventListenerAdapter(CreateFlightLoadUseCase createFlightLoadUseCase) {
        this.createFlightLoadUseCase = createFlightLoadUseCase;
    }

    // a flight announced by the flights module gets an empty load in cargo
    @ApplicationModuleListener
    void handleFlightCreatedEvent(FlightCreatedEvent event) {
        createFlightLoadUseCase.create(new CreateFlightLoadCommand(event.flightId(), event.arrivalAirport()));
    }
}
