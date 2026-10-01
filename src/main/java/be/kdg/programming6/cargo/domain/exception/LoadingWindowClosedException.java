package be.kdg.programming6.cargo.domain.exception;

public class LoadingWindowClosedException extends RuntimeException {
    public LoadingWindowClosedException() {
        super("The loading window is closed; no position changes are allowed");
    }
}
