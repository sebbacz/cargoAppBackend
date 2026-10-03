package be.kdg.programming6.cargo.domain;

import be.kdg.programming6.common.AirportCode;

import java.util.Objects;


public class UldBooking {

    private final UldCode uldCode;
    private final Weight weight;
    private final AirportCode destination;
    private Position position;

    public UldBooking(UldCode uldCode, Weight weight, AirportCode destination) {
        this.uldCode = Objects.requireNonNull(uldCode, "ULD code must not be null");
        this.weight = Objects.requireNonNull(weight, "Weight must not be null");
        this.destination = Objects.requireNonNull(destination, "Destination must not be null");
    }

    public void assignPosition(Position position) {
        this.position = Objects.requireNonNull(position);
    }

    public void clearPosition() {
        this.position = null;
    }

    public boolean hasPosition() {
        return position != null;
    }

    public UldCode uldCode() { return uldCode; }
    public Weight weight() { return weight; }
    public AirportCode destination() { return destination; }
    public Position position() { return position; }
}
