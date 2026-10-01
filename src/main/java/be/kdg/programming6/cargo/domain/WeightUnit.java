package be.kdg.programming6.cargo.domain;

import java.math.BigDecimal;

public enum WeightUnit {
    KG, LB;

    // IATA standard conversion factor
    private static final BigDecimal LB_TO_KG = new BigDecimal("0.45359237");

    public BigDecimal toKilograms(BigDecimal value) {
        return switch (this) {
            case KG -> value;
            case LB -> value.multiply(LB_TO_KG);
        };
    }
}
