package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.domain.LoadingWindow;
import be.kdg.programming6.flights.port.in.LoadingWindowQuery;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

// an unknown flight has no open window, so cargo refuses the change
@Service
class DefaultLoadingWindowQuery implements LoadingWindowQuery {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;

    DefaultLoadingWindowQuery(FlightLoadPort flightLoadPort, FlightPolicyLoadPort flightPolicyLoadPort) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
    }

    // always reads live policy so an admin change applies without a restart
    @Override
    @Transactional(readOnly = true)
    public boolean isLoadingWindowOpen(FlightId flightId) {
        return flightLoadPort.findById(flightId)
                .map(flight -> {
                    FlightPolicy policy = flightPolicyLoadPort.get();
                    LoadingWindow window = flight.computeLoadingWindow(
                            policy.loadingWindowOpening(),
                            policy.loadingWindowClosing()
                    );
                    return window.isOpen(OffsetDateTime.now());
                })
                .orElse(false);
    }
}
