package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.common.FlightId;


public interface LoadingWindowPort {
    boolean isLoadingWindowOpen(FlightId flightId);
}
