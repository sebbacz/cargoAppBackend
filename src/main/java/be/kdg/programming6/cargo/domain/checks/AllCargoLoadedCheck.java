package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.common.AirportCode;

import java.util.List;


//  unplaced ULDs warn but do not block finalisation
public class AllCargoLoadedCheck implements LoadCheck {

    private static final String NAME = "All cargo loaded";

    @Override
    public CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy) {
        List<UldBooking> unplaced = load.bookings().stream()
                .filter(b -> !b.hasPosition())
                .toList();

        if (unplaced.isEmpty()) {
            return CheckResult.pass(NAME, CheckKind.SOFT);
        }

        String codes = unplaced.stream()
                .map(b -> b.uldCode().toString())
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        return CheckResult.fail(NAME, CheckKind.SOFT,
                "The following booked ULDs have no position and will stay behind: " + codes);
    }
}
