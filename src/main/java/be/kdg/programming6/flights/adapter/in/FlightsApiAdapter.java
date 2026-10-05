package be.kdg.programming6.flights.adapter.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.FlightsApi;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.domain.LoadingWindow;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Component
class FlightsApiAdapter implements FlightsApi {

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    FlightsApiAdapter(FlightLoadPort flightLoadPort,
                      FlightPolicyLoadPort flightPolicyLoadPort,
                      List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
        this.flightUpdatePorts = flightUpdatePorts;
    }


    // refetch every call so admin changes take effect immediately without a restart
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

    @Override
    public void purgeFlightsBefore(LocalDate cutoff) {
        flightLoadPort.findAllScheduledBefore(cutoff)
                .forEach(flight -> flightUpdatePorts.forEach(port -> port.delete(flight.id())));
    }
}
