package be.kdg.programming6.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;

// from the domain into clear answers for the frontend
// make 400 meaningful  error instead of pure 500
@RestControllerAdvice
public class RestExceptionHandler {

    // input the business does not accept (for example egative weight, unknown flight, bad date)
    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class})
    public ResponseEntity<Map<String, Object>> badRequest(RuntimeException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // submitted form broke a rule on arrival
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> unreadable(HttpMessageNotReadableException e) {
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        return error(HttpStatus.BAD_REQUEST, cause.getMessage());
    }

    // action not allowed right now (for example finalising the load with unconfirmed soft warnings)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> conflict(IllegalStateException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    // same simple error format everywhere so the frontend can show it to the operator
    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "message", message != null ? message : status.getReasonPhrase()));
    }
}
