package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.port.in.CreateFlightCommand;
import be.kdg.programming6.flights.port.in.CreateFlightUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

// schedules a single flight and notifies partners via FLM
@Service
class DefaultCreateFlightUseCase implements CreateFlightUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultCreateFlightUseCase.class);

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultCreateFlightUseCase(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = flightUpdatePorts;
    }

    @Override
    public boolean createIfAbsent(CreateFlightCommand command) {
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
