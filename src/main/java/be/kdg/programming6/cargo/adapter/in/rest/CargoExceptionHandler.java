package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.domain.exception.HardCheckFailedException;
import be.kdg.programming6.cargo.domain.exception.LoadAlreadyFinalisedException;
import be.kdg.programming6.cargo.domain.exception.LoadingWindowClosedException;
import be.kdg.programming6.cargo.domain.exception.PositionOccupiedException;
import be.kdg.programming6.cargo.domain.exception.SoftWarningsNotConfirmedException;
import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.cargo.domain.exception.UldNotBookedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;


@RestControllerAdvice(basePackageClasses = CargoExceptionHandler.class)
class CargoExceptionHandler {

    // the flight has no load yet, or the uld is not booked on it
    @ExceptionHandler({FlightLoadNotFoundException.class, UldNotBookedException.class})
    ResponseEntity<Map<String, Object>> notFound(RuntimeException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // the load is not in a state that allows the change
    @ExceptionHandler({LoadingWindowClosedException.class, LoadAlreadyFinalisedException.class,
            UldAlreadyBookedException.class, SoftWarningsNotConfirmedException.class, PositionOccupiedException.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    // a failed hard check blocks finalisation, so the load planner sees which check failed and why
    @ExceptionHandler(HardCheckFailedException.class)
    ResponseEntity<Map<String, Object>> hardCheckFailed(HardCheckFailedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", HttpStatus.CONFLICT.value(), "message", e.getMessage(),
                        "report", CheckReportResponse.from(e.getReport())));
    }

    // invalid input, for exaple wrong  position or uld code
    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class})
    ResponseEntity<Map<String, Object>> badRequest(RuntimeException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // the json body could not be read
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> unreadable(HttpMessageNotReadableException e) {
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return error(HttpStatus.BAD_REQUEST, cause.getMessage());
    }

    //exception without a message gets the status text
    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        String text = message != null ? message : status.getReasonPhrase();
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", text));
    }
}
