package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.exception.ActualTimeToleranceExceededException;
import be.kdg.programming6.flights.domain.exception.ArrivalBeforeDepartureException;
import be.kdg.programming6.flights.domain.exception.DelayNotFoundException;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.domain.exception.InvalidFlightStateException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;


@RestControllerAdvice(basePackageClasses = FlightsExceptionHandler.class)
class FlightsExceptionHandler {

    // unknown flight or delay key in the url
    @ExceptionHandler({FlightNotFoundException.class, DelayNotFoundException.class})
    ResponseEntity<Map<String, Object>> notFound(RuntimeException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // wrong state, load not final yet, or later than the tolerance without a delay
    @ExceptionHandler({InvalidFlightStateException.class, LoadNotFinalisedException.class,
            ActualTimeToleranceExceededException.class, ArrivalBeforeDepartureException.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    // input the business does not accept (for example a bad date)
    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class})
    ResponseEntity<Map<String, Object>> badRequest(RuntimeException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // submitted form broke a rule on arrival, show the deepest cause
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
