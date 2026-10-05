package be.kdg.programming6.flights.adapter.in.listeners;

import be.kdg.programming6.common.events.LoadDeclaredFinal;
import be.kdg.programming6.flights.port.in.MarkLoadFinalisedUseCase;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class LoadDeclaredFinalListenerAdapter {

    private final MarkLoadFinalisedUseCase markLoadFinalisedUseCase;

    LoadDeclaredFinalListenerAdapter(MarkLoadFinalisedUseCase markLoadFinalisedUseCase) {
        this.markLoadFinalisedUseCase = markLoadFinalisedUseCase;
    }

    @EventListener
    void on(LoadDeclaredFinal event) {
        markLoadFinalisedUseCase.markFinalised(event.flightId());
    }
}
