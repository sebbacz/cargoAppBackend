package be.kdg.programming6.flights.domain;

import java.util.Objects;
import java.util.UUID;

public record DelayId(UUID value) {

    public DelayId {
        Objects.requireNonNull(value, "Delay id must not be null");
    }

    public static DelayId generate() {
        return new DelayId(UUID.randomUUID());
    }
}
