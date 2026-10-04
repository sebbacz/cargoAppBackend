package be.kdg.programming6.flights.domain;

import java.time.OffsetDateTime;
import java.util.Objects;


public record LoadingWindow(OffsetDateTime opensAt, OffsetDateTime closesAt) {

    public LoadingWindow {
        Objects.requireNonNull(opensAt, "opensAt must not be null");
        Objects.requireNonNull(closesAt, "closesAt must not be null");
    }

    public boolean isOpen(OffsetDateTime now) {
        return !now.isBefore(opensAt) && now.isBefore(closesAt);
    }

    public boolean isClosed(OffsetDateTime now) {
        return !isOpen(now);
    }
}
