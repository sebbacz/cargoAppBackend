package be.kdg.programming6.cargo.domain.exception;

public class LoadAlreadyFinalisedException extends RuntimeException {
    public LoadAlreadyFinalisedException() {
        super("Load has already been declared final and cannot be changed");
    }
}
