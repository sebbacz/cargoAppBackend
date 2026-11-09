package be.kdg.programming6.cargo.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;


public record CargoPolicy(
        BigDecimal maxLateralWeightDifferencePercent,
        CheckKind offloadingCheckKind
) {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    public CargoPolicy {
        // beyond 100% one side would carry more than twice the other
        if (maxLateralWeightDifferencePercent == null || maxLateralWeightDifferencePercent.signum() < 0
                || maxLateralWeightDifferencePercent.compareTo(HUNDRED) > 0)
            throw new IllegalArgumentException("Max lateral weight difference must be between 0 and 100 percent");
        if (offloadingCheckKind == null)
            throw new IllegalArgumentException("Offloading check kind must not be null");
    }

    // used when no policy row is stored yet, the values of the project description
    public static CargoPolicy defaults() {
        return new CargoPolicy(new BigDecimal("10.0"), CheckKind.HARD);
    }

    // the heavier side may weigh at most the allowed percentage more than the lighter side
    public boolean isBalanced(BigDecimal leftKg, BigDecimal rightKg) {
        BigDecimal heavierSide = leftKg.max(rightKg);
        BigDecimal lighterSide = leftKg.min(rightKg);

        // nothing loaded yet
        if (heavierSide.compareTo(BigDecimal.ZERO) == 0) {
            return true;
        }
        // cargo on one side only
        if (lighterSide.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }

        // how many kg more the heavier side carries
        BigDecimal difference = heavierSide.subtract(lighterSide);

        //  difference as a percentage of the lighter side
        //  and keep 10 decimals so a value just over the limit is not rounded down to it
        BigDecimal differencePercent = difference.multiply(HUNDRED).divide(lighterSide, 10, RoundingMode.HALF_UP);

        // exactly at the limit is still balanced
        return differencePercent.compareTo(maxLateralWeightDifferencePercent) <= 0;
    }
}
