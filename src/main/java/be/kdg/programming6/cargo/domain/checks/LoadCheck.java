package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.domain.CheckResult;
import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.FloorPlan;
import be.kdg.programming6.common.AirportCode;


public interface LoadCheck {
    CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy);
}
