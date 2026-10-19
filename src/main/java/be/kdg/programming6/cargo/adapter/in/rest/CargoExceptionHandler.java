package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.domain.exception.HardCheckFailedException;
import be.kdg.programming6.cargo.domain.exception.LoadAlreadyFinalisedException;
import be.kdg.programming6.cargo.domain.exception.LoadingWindowClosedException;
import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;


@RestControllerAdvice(basePackageClasses = CargoExceptionHandler.class)
class CargoExceptionHandler {

    // the flight has no load yet, its schedule may not have been announced
    @ExceptionHandler(FlightLoadNotFoundException.class)
    ResponseEntity<Map<String, Object>> notFound(FlightLoadNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", HttpStatus.NOT_FOUND.value(), "message", e.getMessage()));
    }

    // the load may only change inside its loading window, never after it is final
    @ExceptionHandler({LoadingWindowClosedException.class, LoadAlreadyFinalisedException.class,
            UldAlreadyBookedException.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", HttpStatus.CONFLICT.value(), "message", e.getMessage()));
    }

    // a failed hard check blocks finalisation, so the load planner sees which check failed and why
    @ExceptionHandler(HardCheckFailedException.class)
    ResponseEntity<Map<String, Object>> hardCheckFailed(HardCheckFailedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", HttpStatus.CONFLICT.value(), "message", e.getMessage(),
                        "report", CheckReportResponse.from(e.report())));
    }
}
