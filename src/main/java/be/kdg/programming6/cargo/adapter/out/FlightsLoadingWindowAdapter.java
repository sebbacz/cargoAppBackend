package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.port.out.LoadingWindowPort;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.FlightsApi;
import org.springframework.stereotype.Component;


@Component
class FlightsLoadingWindowAdapter implements LoadingWindowPort {

    private final FlightsApi flightsApi;

    FlightsLoadingWindowAdapter(FlightsApi flightsApi) {
        this.flightsApi = flightsApi;
    }

    @Override
    public boolean isLoadingWindowOpen(FlightId flightId) {
        return flightsApi.isLoadingWindowOpen(flightId);
    }
}
