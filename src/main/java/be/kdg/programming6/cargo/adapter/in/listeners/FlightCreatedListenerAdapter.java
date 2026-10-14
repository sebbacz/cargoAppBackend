package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.FloorPlan;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;



import java.util.List;

// creates the matching FlightLoad so cargo is ready to receive ulds
@Component
class FlightCreatedListenerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(FlightCreatedListenerAdapter.class);

    private final CargoLoadPort cargoLoadPort;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    FlightCreatedListenerAdapter(CargoLoadPort cargoLoadPort, List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoUpdatePorts = cargoUpdatePorts;
    }

    @EventListener
    void on(FlightCreatedEvent event) {
        if (cargoLoadPort.findByFlightId(event.flightId()).isPresent()) {
            logger.warn("flight laod already exists for {}, skipping creation", event.flightId());
            return;
        }
        // B747-400F
        FlightLoad load = FlightLoad.create(event.flightId(), event.arrivalAirport(), FloorPlan.boeing747400MainDeck());
        cargoUpdatePorts.forEach(port -> port.update(load));
    }
}
