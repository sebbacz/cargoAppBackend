package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;

public interface LoadingWindowQuery {
    boolean isLoadingWindowOpen(FlightId flightId);
}
