package be.kdg.programming6.cargo.domain.exception;

public class SoftWarningsNotConfirmedException extends RuntimeException {
    public SoftWarningsNotConfirmedException() {
        super("Soft check warnings must be confirmed by the load planner before finalisation");
    }
}
