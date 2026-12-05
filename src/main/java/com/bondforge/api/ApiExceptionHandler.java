package com.bondforge.api;

import com.bondforge.persistence.MarketDataNotFoundException;
import com.bondforge.persistence.BondNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

        @ExceptionHandler({
                BondNotFoundException.class,
                MarketDataNotFoundException.class
        })
        public ResponseEntity<Map<String, Object>> handleNotFound(
                RuntimeException exception
        ) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
        }

    @ExceptionHandler({
            DuplicateKeyException.class,
            DataIntegrityViolationException.class
    })
    public ResponseEntity<Map<String, Object>> handleConflict(
            RuntimeException exception
    ) {
        return response(HttpStatus.CONFLICT, "A record with this key already exists");
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentNotValidException.class
    })
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            Exception exception
    ) {
        String message = exception instanceof MethodArgumentNotValidException validation
                ? validation.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getField() + ": " + error.getDefaultMessage())
                    .findFirst()
                    .orElse("Request validation failed")
                : exception.getMessage();

        return response(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<Map<String, Object>> response(
            HttpStatus status,
            String message
    ) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        ));
    }
}