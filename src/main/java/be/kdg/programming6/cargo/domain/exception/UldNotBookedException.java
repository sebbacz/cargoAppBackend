package be.kdg.programming6.cargo.domain.exception;

import be.kdg.programming6.cargo.domain.UldCode;

// only booked freight can get a position
public class UldNotBookedException extends RuntimeException {
    public UldNotBookedException(UldCode code) {
        super("ULD %s is not booked on this flight".formatted(code));
    }
}
