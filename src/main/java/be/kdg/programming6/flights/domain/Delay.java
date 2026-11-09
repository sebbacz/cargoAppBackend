package be.kdg.programming6.flights.domain;

import java.util.Objects;

public class Delay {

    // 12h max so beyond that the flight is rescheduled, not delayed
    private static final int MIN_MINUTES = 1;
    private static final int MAX_MINUTES = 720;

    private final DelayId id;
    private DelayCode code;
    private int minutes;
    private String description;
    private final DelayType type;

    public Delay(DelayId id, DelayCode code, int minutes, String description, DelayType type) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        applyChange(code, minutes, description);
    }

    // only the flight changes its delays, always through an event
    void change(DelayCode code, int minutes, String description) {
        applyChange(code, minutes, description);
    }

    private void applyChange(DelayCode code, int minutes, String description) {
        Objects.requireNonNull(code, "Delay code must not be null");
        Objects.requireNonNull(description, "Description must not be null");
        if (description.isBlank()) throw new IllegalArgumentException("Description must not be blank");
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException(
                "Delay minutes must be between %d and %d, was %d".formatted(MIN_MINUTES, MAX_MINUTES, minutes));
        }
        this.code = code;
        this.minutes = minutes;
        this.description = description;
    }

    public DelayId getId() {
        return id;
    }
    public DelayCode getCode() {
        return code; }
    public int getMinutes() {
        return minutes;
    }
    public String getDescription() {
        return description;
    }
    public DelayType getType() {
        return type;
    }
}
