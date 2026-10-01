package be.kdg.programming6.common;

import java.util.Objects;

public record AirportCode(String code) {

    public AirportCode {
        Objects.requireNonNull(code, "Airport code must not be null");
        if (!code.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Airport code must be exactly 3 uppercase letters: " + code);
        }
    }

    @Override
    public String toString() {
        return code;
    }
}
