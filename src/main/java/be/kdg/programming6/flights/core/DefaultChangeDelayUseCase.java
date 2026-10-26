package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.port.in.ChangeDelayCommand;
import be.kdg.programming6.flights.port.in.ChangeDelayUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// flight planner corrects the minutes or description of an existing delay
@Service
class DefaultChangeDelayUseCase implements ChangeDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultChangeDelayUseCase(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public void change(ChangeDelayCommand command) {
        Flight flight = flightLoadPort.findById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        flight.changeDelay(command.delayId(), command.code(), command.minutes(), command.description());
        flightUpdatePorts.forEach(port -> port.update(flight));
    }
}
