package be.kdg.programming6.cargo.domain;

import java.util.Objects;
import java.util.Set;

// floor-plan position
public record Position(String code) {

    private static final Set<String> SINGLE_POSITIONS = Set.of("A1", "A2", "B1", "X");

    public Position {
        Objects.requireNonNull(code, "Position code must not be null");
        if (code.isBlank()) {
            throw new IllegalArgumentException("Position code must not be blank");
        }
    }

    public PositionSide side() {
        if (SINGLE_POSITIONS.contains(code)) return PositionSide.SINGLE;
        if (code.endsWith("L")) return PositionSide.LEFT;
        if (code.endsWith("R")) return PositionSide.RIGHT;
        throw new IllegalStateException("Cannot determine side for position: " + code);
    }

    public boolean isExcludedFromLateralBalance() {
        return SINGLE_POSITIONS.contains(code);
    }

    public boolean isNose() {
        return code.equals("A1") || code.equals("A2") || code.equals("B1");
    }

    public boolean isTail() {
        return code.equals("X");
    }

    @Override
    public String toString() {
        return code;
    }
}
