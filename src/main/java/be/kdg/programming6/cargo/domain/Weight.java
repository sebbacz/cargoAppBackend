package be.kdg.programming6.cargo.domain;

import java.math.BigDecimal;
import java.util.Objects;


public record Weight(BigDecimal value, WeightUnit unit) {

    public Weight {
        Objects.requireNonNull(unit, "Weight unit must not be null");
        Objects.requireNonNull(value, "Weight value must not be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Weight cannot be negative: " + value);
        }
    }

    public BigDecimal inKilograms() {
        return unit.toKilograms(value);
    }

    public Weight toKilograms() {
        return unit == WeightUnit.KG ? this : new Weight(inKilograms(), WeightUnit.KG);
    }
}
