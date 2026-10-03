package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.common.AirportCode;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// verifies that through-loaded ULDs do not physically block the offloading route of locally-destined ULDs
public class OffloadingCheck implements LoadCheck {

    private static final String NAME = "Offloading";

    @Override
    public CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy) {
        CheckKind kind = policy.offloadingCheckKind();

        Map<Position, UldBooking> positionMap = load.placedBookings().stream()
                .collect(Collectors.toMap(UldBooking::position, b -> b));

        List<UldBooking> toUnload = load.placedBookings().stream()
                .filter(b -> b.destination().equals(flightDestination))
                .toList();

        for (UldBooking uld : toUnload) {
            List<Position> route = floorPlan.routeToDoor(uld.position());
            for (Position routePos : route) {
                UldBooking blocker = positionMap.get(routePos);
                if (blocker != null && !blocker.destination().equals(flightDestination)) {
                    return CheckResult.fail(NAME, kind,
                            "ULD %s (→%s) blocks the offloading route of ULD %s (→%s) at position %s"
                                    .formatted(blocker.uldCode(), blocker.destination(),
                                            uld.uldCode(), uld.destination(), routePos));
                }
            }
        }
        return CheckResult.pass(NAME, kind);
    }
}
