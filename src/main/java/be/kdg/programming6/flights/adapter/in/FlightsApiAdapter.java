package be.kdg.programming6.flights.adapter.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.FlightsApi;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.domain.LoadingWindow;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
class FlightsApiAdapter implements FlightsApi {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;

    FlightsApiAdapter(FlightLoadPort flightLoadPort, FlightPolicyLoadPort flightPolicyLoadPort) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
    }

    // answers whether the loading window is currently open for this flight
    // always reads live policy so an admin change applies without a restart
    @Override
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
