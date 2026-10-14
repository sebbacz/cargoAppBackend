package be.kdg.programming6.common;

public class InvalidTelegramException extends RuntimeException {
    public InvalidTelegramException(String message) {
        super(message);
    }
}
