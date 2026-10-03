package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.CheckKind;

import java.math.BigDecimal;


public record UpdateCargoPolicyCommand(
        BigDecimal maxLateralWeightDifferencePercent,
        CheckKind offloadingConstraint
) {
    public UpdateCargoPolicyCommand {
        if (maxLateralWeightDifferencePercent != null &&
                (maxLateralWeightDifferencePercent.compareTo(BigDecimal.ZERO) < 0 ||
                 maxLateralWeightDifferencePercent.compareTo(new BigDecimal("100")) > 0))
            throw new IllegalArgumentException("Lateral weight difference must be between 0 and 100%");
    }
}
