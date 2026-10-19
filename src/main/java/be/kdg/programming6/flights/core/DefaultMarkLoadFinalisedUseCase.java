package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.port.in.MarkLoadFinalisedUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// reacts to LoadDeclaredFinal from the cargo bounded context
// marks the flight so the departure can be recorded
@Service
class DefaultMarkLoadFinalisedUseCase implements MarkLoadFinalisedUseCase {

    private final FlightLoadPort flightLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultMarkLoadFinalisedUseCase(FlightLoadPort flightLoadPort, List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightUpdatePorts = flightUpdatePorts;
    }

    @Override
    @Transactional
    public void markFinalised(FlightId flightId) {
        Flight flight = flightLoadPort.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId));
        flight.markLoadFinalised();
        flightUpdatePorts.forEach(port -> port.update(flight));
    }
}
