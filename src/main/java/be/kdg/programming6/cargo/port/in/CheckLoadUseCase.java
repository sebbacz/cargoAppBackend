package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.CheckReport;
import be.kdg.programming6.common.FlightId;


public interface CheckLoadUseCase {
    CheckReport check(FlightId flightId);
}
