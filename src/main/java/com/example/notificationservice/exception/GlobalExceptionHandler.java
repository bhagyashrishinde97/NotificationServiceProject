package com.example.notificationservice.exception;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;
import java.util.stream.Collectors;
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
@ExceptionHandler(NotificationException.class)
public ResponseEntity<ApiResponse> handleNotificationException(NotificationException ex) {
    log.error("Notification error: {}", ex.getMessage());
    return ResponseEntity.badRequest()
            .body(new ApiResponse(Optional.ofNullable(ex.getMessage())
                    .orElse("Notification error occurred"), false, HttpStatus.BAD_REQUEST));
}
@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> String.format("%s: %s", e.getField(), e.getDefaultMessage()))
                .collect(Collectors.joining(", "));

        log.error("Validation errors: {}", errors);
        return ResponseEntity.badRequest()
                .body(new ApiResponse(errors, false, HttpStatus.BAD_REQUEST));
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        log.error("Constraint violation: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(new ApiResponse(ex.getMessage(), false, HttpStatus.BAD_REQUEST));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGenericException(Exception ex) {
        log.error("Unhandled exception: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse(
                        "An internal error occurred. Please contact support.",
                        false,
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));}
}
