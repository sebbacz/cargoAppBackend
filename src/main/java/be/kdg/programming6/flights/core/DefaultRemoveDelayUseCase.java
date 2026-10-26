package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.port.in.RemoveDelayCommand;
import be.kdg.programming6.flights.port.in.RemoveDelayUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// flight planner removes a delay
// removing the last departure delay resets ETD to STD and re annotntatrs via MVT-ED + MVT-EA
@Service
class DefaultRemoveDelayUseCase implements RemoveDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultRemoveDelayUseCase(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public void remove(RemoveDelayCommand command) {
        Flight flight = flightLoadPort.findById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        flight.removeDelay(command.delayId());
        flightUpdatePorts.forEach(port -> port.update(flight));
    }
}
