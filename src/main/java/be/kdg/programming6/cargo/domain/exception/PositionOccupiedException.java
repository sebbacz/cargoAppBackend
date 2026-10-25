package be.kdg.programming6.cargo.domain.exception;

import be.kdg.programming6.cargo.domain.Position;

// a position holds at most one uld
public class PositionOccupiedException extends RuntimeException {
    public PositionOccupiedException(Position position) {
        super("Position %s is already occupied".formatted(position));
    }
}
