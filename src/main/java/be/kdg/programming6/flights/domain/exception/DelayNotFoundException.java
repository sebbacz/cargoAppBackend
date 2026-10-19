package be.kdg.programming6.flights.domain.exception;

import be.kdg.programming6.flights.domain.DelayId;

public class DelayNotFoundException extends RuntimeException {
    public DelayNotFoundException(DelayId delayId) {
        super("Delay not found: " + delayId);
    }
}
