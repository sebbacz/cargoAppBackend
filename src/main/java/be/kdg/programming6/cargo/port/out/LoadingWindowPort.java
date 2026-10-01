package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.common.FlightId;

// plain boolean keeps cargo free of flights' internal LoadingWindow type
public interface LoadingWindowPort {
    boolean isLoadingWindowOpen(FlightId flightId);
}
