package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
class FlightEventPublisherAdapter implements FlightUpdatePort {

    private final ApplicationEventPublisher publisher;

    FlightEventPublisherAdapter(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void update(Flight flight) {
        flight.getDomainEvents().forEach(publisher::publishEvent);
        flight.clearDomainEvents();
    }

    @Override
    public void delete(FlightId id) {

    }
}
