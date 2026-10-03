package be.kdg.programming6.cargo.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;


public record CargoPolicy(
        BigDecimal maxLateralWeightDifferencePercent,
        CheckKind offloadingCheckKind
) {
    public static CargoPolicy defaults() {
        return new CargoPolicy(new BigDecimal("10.0"), CheckKind.HARD);
    }

    public boolean isLateralImbalanceAcceptable(BigDecimal leftKg, BigDecimal rightKg) {
        // both sides empty = balanced (no cargo yet)
        // one side empty with the other loaded = always fails
        if (leftKg.compareTo(BigDecimal.ZERO) == 0 && rightKg.compareTo(BigDecimal.ZERO) == 0) return true;
        BigDecimal heavier = leftKg.max(rightKg);
        BigDecimal lighter = leftKg.min(rightKg);
        if (lighter.compareTo(BigDecimal.ZERO) == 0) return false;
        BigDecimal pctDifference = heavier.subtract(lighter)
                .divide(lighter, 10, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        return pctDifference.compareTo(maxLateralWeightDifferencePercent) <= 0;
    }

    public boolean isOffloadingCheckHard() {
        return offloadingCheckKind == CheckKind.HARD;
    }
}
