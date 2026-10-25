package be.kdg.programming6.flights.adapter.in.listeners;

import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;
import be.kdg.programming6.flights.port.in.MarkLoadFinalisedUseCase;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class CargoEventListenerAdapter {

    private final MarkLoadFinalisedUseCase markLoadFinalisedUseCase;

    CargoEventListenerAdapter(MarkLoadFinalisedUseCase markLoadFinalisedUseCase) {
        this.markLoadFinalisedUseCase = markLoadFinalisedUseCase;
    }

    // runs after cargo so until then a departure is refused with a clear reason, as the spec allows
    @ApplicationModuleListener
    void handleLoadDeclaredFinalEvent(LoadDeclaredFinalEvent event) {
        markLoadFinalisedUseCase.markFinalised(event.flightId());
    }
}
