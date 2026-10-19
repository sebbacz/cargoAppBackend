package be.kdg.programming6.flights.adapter.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.FlightsApi;
import be.kdg.programming6.flights.port.in.LoadingWindowQuery;
import org.springframework.stereotype.Component;

// flights owns the flight times and policy, so cargo asks here instead of keeping its own copy
@Component
class FlightsApiAdapter implements FlightsApi {

    private final LoadingWindowQuery loadingWindowQuery;

    FlightsApiAdapter(LoadingWindowQuery loadingWindowQuery) {
        this.loadingWindowQuery = loadingWindowQuery;
    }

    // a load planner may only change the load between STD minus the opening offset and ETD minus the closing offset
    @Override
    public boolean isLoadingWindowOpen(FlightId flightId) {
        return loadingWindowQuery.isLoadingWindowOpen(flightId);
    }
}
