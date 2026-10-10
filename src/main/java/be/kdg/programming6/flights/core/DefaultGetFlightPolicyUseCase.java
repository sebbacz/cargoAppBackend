package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.GetFlightPolicyUseCase;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// admin reads the current configurable thresholds
// loading window offsets, actual-time tolerance, flight retention period
@Service
class DefaultGetFlightPolicyUseCase implements GetFlightPolicyUseCase {

    private final FlightPolicyLoadPort flightPolicyLoadPort;

    DefaultGetFlightPolicyUseCase(FlightPolicyLoadPort flightPolicyLoadPort) {
        this.flightPolicyLoadPort = flightPolicyLoadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public FlightPolicy getFlightPolicy() {
        return flightPolicyLoadPort.get();
    }
}
