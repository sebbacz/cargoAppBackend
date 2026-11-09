package be.kdg.programming6.simulation.adapter.in.rest;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;


// disabled in production
@Profile("!prod")
@RestControllerAdvice(basePackageClasses = SimulationExceptionHandler.class)
class SimulationExceptionHandler {


    // invalid input,4 exaple bad date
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

    // exception without a message gets the status text
    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        String text = message != null ? message : status.getReasonPhrase();
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", text));
    }
}
