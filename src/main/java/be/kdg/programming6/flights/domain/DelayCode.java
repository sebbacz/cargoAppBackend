package be.kdg.programming6.flights.domain;

import java.util.Objects;

public record DelayCode(String value) {

    public DelayCode {
        Objects.requireNonNull(value, "Delay code must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Delay code must not be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
