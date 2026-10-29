package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Delay;
import be.kdg.programming6.flights.domain.DelayId;
import be.kdg.programming6.flights.domain.DelayType;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.port.in.RegisterDelayCommand;
import be.kdg.programming6.flights.port.in.RegisterDelayUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// flight planner registers a departure or arrival delay (1–720 min, IATA code + desc
// a departure delay shifts both ETD and ETA and sends MVT-ED + MVT-EA
// an arrival delay shifts only ETA and sends MVT-EA
@Service
class DefaultRegisterDelayUseCase implements RegisterDelayUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultRegisterDelayUseCase(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public DelayId register(RegisterDelayCommand command) {
        Flight flight = flightLoadPort.findById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        Delay delay;
        if (command.type() == DelayType.DEPARTURE) {
            delay = flight.registerDepartureDelay(command.code(), command.minutes(), command.description());
        } else {
            delay = flight.registerArrivalDelay(command.code(), command.minutes(), command.description());
        }
        flightUpdatePorts.forEach(port -> port.update(flight));
        return delay.getId();
    }
}
