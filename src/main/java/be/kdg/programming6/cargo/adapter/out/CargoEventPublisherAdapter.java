package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// ensure events are published only after InMemoryCargoAdapter
@Component
@Order(2)
class CargoEventPublisherAdapter implements CargoUpdatePort {

    private final ApplicationEventPublisher publisher;

    CargoEventPublisherAdapter(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void update(FlightLoad flightLoad) {
        flightLoad.getDomainEvents().forEach(publisher::publishEvent);
        flightLoad.clearDomainEvents();
    }
}
