package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.FlightPolicyQuery;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// admin reads the current configurable limits
// loading window offsets
@Service
class DefaultFlightPolicyQuery implements FlightPolicyQuery {

    private final FlightPolicyLoadPort flightPolicyLoadPort;

    DefaultFlightPolicyQuery(FlightPolicyLoadPort flightPolicyLoadPort) {
        this.flightPolicyLoadPort = flightPolicyLoadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public FlightPolicy flightPolicy() {
        return flightPolicyLoadPort.get();
    }
}
