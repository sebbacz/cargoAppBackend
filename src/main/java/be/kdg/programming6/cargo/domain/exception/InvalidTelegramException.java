package be.kdg.programming6.cargo.domain.exception;

public class InvalidTelegramException extends RuntimeException {
    public InvalidTelegramException(String message) {
        super(message);
    }
}
