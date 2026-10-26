package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.RecordActualDepartureCommand;
import be.kdg.programming6.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// flight planner records the ATD once the aircraft has left ->> the flight moves to DEPARTED and partners receive MVT-AD
// departure is only allowed after the load has been declared final
@Service
class DefaultRecordActualDepartureUseCase implements RecordActualDepartureUseCase {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultRecordActualDepartureUseCase(FlightLoadPort flightLoadPort,
                                        FlightPolicyLoadPort flightPolicyLoadPort,
                                        List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public void recordDeparture(RecordActualDepartureCommand command) {
        FlightPolicy policy = flightPolicyLoadPort.get();
        Flight flight = flightLoadPort.findById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        flight.recordActualDeparture(command.atd(), policy.actualTimeTolerance());
        flightUpdatePorts.forEach(port -> port.update(flight));
    }
}
