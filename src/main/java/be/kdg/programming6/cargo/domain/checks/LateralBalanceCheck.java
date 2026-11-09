package be.kdg.programming6.cargo.domain.checks;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.common.AirportCode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

//  checks that left/right side weight difference
public class LateralBalanceCheck implements LoadCheck {

    private static final String NAME = "Lateral balance";

    @Override
    public CheckResult check(FlightLoad load, FloorPlan floorPlan, AirportCode flightDestination, CargoPolicy policy) {
        // only LEFT/RIGHT side bookings contribute
        // SINGLE (nose/tail) positions are excluded
        List<UldBooking> placed = load.getPlacedBookings();

        // sides are compared in kilograms, whatever unit each ULD was booked in
        BigDecimal leftKg = placed.stream()
                .filter(b -> b.getPosition().side() == PositionSide.LEFT)
                .map(b -> b.getWeight().inKilograms())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal rightKg = placed.stream()
                .filter(b -> b.getPosition().side() == PositionSide.RIGHT)
                .map(b -> b.getWeight().inKilograms())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //  admin sets the allowed difference in the cargo policy
        if (policy.isBalanced(leftKg, rightKg)) {
            return CheckResult.pass(NAME, CheckKind.HARD);
        }

        // tells the load planner which side to lighten
        BigDecimal heavier = leftKg.max(rightKg);
        BigDecimal lighter = leftKg.min(rightKg);
        String side = leftKg.compareTo(rightKg) > 0 ? "left" : "right";
        // an unbalanced aircraft may not depart, so this blocks finalisation
        return CheckResult.fail(NAME, CheckKind.HARD,
                "weight on %s side (%s kg) exceeds %s kg by more than %s%%"
                        .formatted(side,
                                heavier.setScale(0, RoundingMode.HALF_UP),
                                lighter.setScale(0, RoundingMode.HALF_UP),
                                policy.maxLateralWeightDifferencePercent()));
    }
}
