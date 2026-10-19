package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.common.FlightId;

public interface FlightLoadQuery {

    // throws FlightLoadNotFoundException when cargo has no load for that flight
    FlightLoad getLoad(FlightId flightId);
}
