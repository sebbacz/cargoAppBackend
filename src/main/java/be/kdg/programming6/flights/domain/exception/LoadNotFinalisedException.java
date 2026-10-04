package be.kdg.programming6.flights.domain.exception;

public class LoadNotFinalisedException extends RuntimeException {
    public LoadNotFinalisedException() {
        super("Load must be declared final before the actual departure can be recorded");
    }
}
