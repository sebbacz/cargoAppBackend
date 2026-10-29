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

    // the flight has no load yet, its schedule may not have been announced
    @ExceptionHandler({FlightLoadNotFoundException.class, UldNotBookedException.class})
    ResponseEntity<Map<String, Object>> notFound(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", HttpStatus.NOT_FOUND.value(), "message", e.getMessage()));
    }


    //  soft warnings must be confirmed before the load can be declared final
    @ExceptionHandler({LoadingWindowClosedException.class, LoadAlreadyFinalisedException.class,
            UldAlreadyBookedException.class, SoftWarningsNotConfirmedException.class, PositionOccupiedException.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", HttpStatus.CONFLICT.value(), "message", e.getMessage()));
    }

    // a failed hard check blocks finalisation, so the load planner sees which check failed and why
    @ExceptionHandler(HardCheckFailedException.class)
    ResponseEntity<Map<String, Object>> hardCheckFailed(HardCheckFailedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", HttpStatus.CONFLICT.value(), "message", e.getMessage(),
                        "report", CheckReportResponse.from(e.getReport())));
    }

    // input the business does not accept (4example a bad date)
    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class})
    ResponseEntity<Map<String, Object>> badRequest(RuntimeException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // submitted form broke a rule on arrival
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> unreadable(HttpMessageNotReadableException e) {
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        return error(HttpStatus.BAD_REQUEST, cause.getMessage());
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", message != null ? message : status.getReasonPhrase()));
    }
}
