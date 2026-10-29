package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.port.in.CreateFlightCommand;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
class FlightCreator {

    private static final Logger logger = LoggerFactory.getLogger(FlightCreator.class);

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    FlightCreator(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Transactional
    boolean createIfAbsent(CreateFlightCommand command) {
        if (flightLoadPort.existsById(command.flightId())) {
            logger.warn("Flight {} already exists, skipping creation", command.flightId());
            return false;
        }
        Flight flight = Flight.schedule(
                command.flightId(),
                command.std(),
                command.sta(),
                command.arrivalAirport(),
                command.aircraftRegistration()
        );
        flightUpdatePorts.forEach(port -> port.update(flight));
        return true;
    }
}
