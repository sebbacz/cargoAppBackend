package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.RecordActualArrivalCommand;
import be.kdg.programming6.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// flight planner records the ATA once the aircraft has landed
// the flight moves to LANDED and partners receive MVT AA
@Service
class DefaultRecordActualArrivalUseCase implements RecordActualArrivalUseCase {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultRecordActualArrivalUseCase(FlightLoadPort flightLoadPort,
                                      FlightPolicyLoadPort flightPolicyLoadPort,
                                      List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public void recordArrival(RecordActualArrivalCommand command) {
        FlightPolicy policy = flightPolicyLoadPort.get();
        Flight flight = flightLoadPort.findById(command.flightId())
                .orElseThrow(() -> new FlightNotFoundException(command.flightId()));
        flight.recordActualArrival(command.ata(), policy.actualTimeTolerance());
        flightUpdatePorts.forEach(port -> port.update(flight));
    }
}
