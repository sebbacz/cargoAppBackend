package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.port.in.CreateFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.CreateFlightLoadUseCase;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

// a flight announced by the flights module gets an empty load in cargo
@Component
class FlightCreatedListenerAdapter {

    private final CreateFlightLoadUseCase createFlightLoadUseCase;

    FlightCreatedListenerAdapter(CreateFlightLoadUseCase createFlightLoadUseCase) {
        this.createFlightLoadUseCase = createFlightLoadUseCase;
    }

    @ApplicationModuleListener
    void on(FlightCreatedEvent event) {
        createFlightLoadUseCase.create(new CreateFlightLoadCommand(event.flightId(), event.arrivalAirport()));
    }
}
