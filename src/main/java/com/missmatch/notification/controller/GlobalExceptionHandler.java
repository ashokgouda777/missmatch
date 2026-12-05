package com.missmatch.notification.controller;

import com.google.firebase.messaging.FirebaseMessagingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Validation failed",
                "details", fieldErrors,
                "timestamp", Instant.now()
        ));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleNotInitialized(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "success", false,
                "error", ex.getMessage(),
                "timestamp", Instant.now()
        ));
    }

    @ExceptionHandler(FirebaseMessagingException.class)
    public ResponseEntity<Map<String, Object>> handleFirebaseError(FirebaseMessagingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                "success", false,
                "error", "FCM delivery failed",
                "messagingErrorCode", String.valueOf(ex.getMessagingErrorCode()),
                "details", ex.getMessage() != null ? ex.getMessage() : "Unknown FCM error",
                "timestamp", Instant.now()
        ));
    }
}
