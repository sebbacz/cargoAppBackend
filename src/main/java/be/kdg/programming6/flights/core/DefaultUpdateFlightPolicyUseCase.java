package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyUseCase;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// admin changes one or more policy thresholds without a new release
// null command fields keep the current value
@Service
class DefaultUpdateFlightPolicyUseCase implements UpdateFlightPolicyUseCase {

    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final FlightPolicyUpdatePort flightPolicyUpdatePort;

    DefaultUpdateFlightPolicyUseCase(FlightPolicyLoadPort flightPolicyLoadPort,
                                     FlightPolicyUpdatePort flightPolicyUpdatePort) {
        this.flightPolicyLoadPort = flightPolicyLoadPort;
        this.flightPolicyUpdatePort = flightPolicyUpdatePort;
    }

    @Override
    @Transactional
    public void updateFlightPolicy(UpdateFlightPolicyCommand command) {
        FlightPolicy current = flightPolicyLoadPort.get();
        FlightPolicy updated = new FlightPolicy(
                command.loadingWindowOpening() != null ? command.loadingWindowOpening() : current.loadingWindowOpening(),
                command.loadingWindowClosing() != null ? command.loadingWindowClosing() : current.loadingWindowClosing(),
                command.actualTimeTolerance() != null ? command.actualTimeTolerance() : current.actualTimeTolerance(),
                command.flightRetentionDays() != null ? command.flightRetentionDays() : current.flightRetentionDays()
        );
        flightPolicyUpdatePort.save(updated);
    }
}
