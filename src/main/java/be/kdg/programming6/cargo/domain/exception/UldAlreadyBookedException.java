package be.kdg.programming6.cargo.domain.exception;

import be.kdg.programming6.cargo.domain.UldCode;

public class UldAlreadyBookedException extends RuntimeException {
    public UldAlreadyBookedException(UldCode code) {
        super("ULD %s is already booked on this flight".formatted(code));
    }
}
