package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.common.AirportCode;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

// verifies that loaded  ULDs do not physically block the offloading route
public class OffloadingCheck implements LoadCheck {

    private static final String NAME = "Offloading";

    @Override
    public CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy) {
        CheckKind kind = policy.offloadingCheckKind();

        Map<Position, UldBooking> positionMap = load.getPlacedBookings().stream()
                .collect(Collectors.toMap(UldBooking::getPosition, b -> b));

        List<UldBooking> toUnload = load.getPlacedBookings().stream()
                .filter(b -> b.getDestination().equals(flightDestination))
                .toList();

        for (UldBooking uld : toUnload) {
            List<Optional<UldBooking>> blockers = floorPlan.routesToDoor(uld.getPosition()).stream()
                    .map(route -> blocker(route, positionMap, flightDestination))
                    .toList();
            // only the chosen route must be clear, so it fails only when every route is blocked
            if (blockers.stream().allMatch(Optional::isPresent)) {
                UldBooking blocker = blockers.getFirst().get();
                return CheckResult.fail(NAME, kind,
                        "ULD %s for %s at position %s blocks the offloading route of ULD %s at position %s"
                                .formatted(blocker.getUldCode(), blocker.getDestination(), blocker.getPosition(),
                                        uld.getUldCode(), uld.getPosition()));
            }
        }
        return CheckResult.pass(NAME, kind);
    }

    // ULDs for the flights destination may be unloaded first, so only other destinations block
    private Optional<UldBooking> blocker(List<Position> route, Map<Position, UldBooking> positionMap,
                                        AirportCode flightDestination) {
        return route.stream()
                .map(positionMap::get)
                .filter(b -> b != null && !b.getDestination().equals(flightDestination))
                .findFirst();
    }
}
