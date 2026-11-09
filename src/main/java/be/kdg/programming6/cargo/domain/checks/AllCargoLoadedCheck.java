package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.common.AirportCode;

import java.util.List;



public class AllCargoLoadedCheck implements LoadCheck {

    private static final String NAME = "All cargo loaded";

    @Override
    public CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy) {
        // booked ULD without a position does not fly
        List<UldBooking> unplaced = load.getBookings().stream()
                .filter(b -> !b.hasPosition())
                .toList();

        if (unplaced.isEmpty()) {
            return CheckResult.pass(NAME, CheckKind.SOFT);
        }

        // the load planner must see which ULDs stay behind
        String codes = unplaced.stream()
                .map(b -> b.getUldCode().toString())
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        return CheckResult.fail(NAME, CheckKind.SOFT,
                "booked ULDs have no position and will stay behind: " + codes);
    }
}
