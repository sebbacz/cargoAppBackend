package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.exception.ActualTimeToleranceExceededException;
import be.kdg.programming6.flights.domain.exception.DelayNotFoundException;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.domain.exception.InvalidFlightStateException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// flight rules refused the action; the planner must always get a clear answer, never a 500
@RestControllerAdvice(basePackageClasses = FlightsExceptionHandler.class)
class FlightsExceptionHandler {

    // unknown flight or delay key in the url
    @ExceptionHandler({FlightNotFoundException.class, DelayNotFoundException.class})
    ResponseEntity<Map<String, Object>> notFound(RuntimeException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // wrong state, load not final yet, or later than the tolerance without a delay
    @ExceptionHandler({InvalidFlightStateException.class, LoadNotFinalisedException.class,
            ActualTimeToleranceExceededException.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", message));
    }
}
