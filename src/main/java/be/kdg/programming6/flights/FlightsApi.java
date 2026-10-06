package be.kdg.programming6.flights;

import be.kdg.programming6.common.FlightId;

public interface FlightsApi {
    boolean isLoadingWindowOpen(FlightId flightId);
}
