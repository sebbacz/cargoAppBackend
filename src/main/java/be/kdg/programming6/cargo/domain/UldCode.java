package be.kdg.programming6.cargo.domain;

import java.util.Objects;

// wrapping the IATA ULD identifier
public record UldCode(String code) {

    public UldCode {
        Objects.requireNonNull(code, "ULD code must not be null");
        if (code.isBlank()) {
            throw new IllegalArgumentException("ULD code must not be blank");
        }
    }

    @Override
    public String toString() {
        return code;
    }
}
