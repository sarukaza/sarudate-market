package com.example.sarudatemarket.exception.handler;

import com.example.sarudatemarket.exception.LoginArgumentNotValidException;
import com.example.sarudatemarket.exception.PurchaseException;
import com.example.sarudatemarket.exception.UserRegistrationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LoginArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleLoginArgumentNotValid(
            LoginArgumentNotValidException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, "InvalidRequest", exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableRequest(
            HttpMessageNotReadableException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, "InvalidRequest", "Request body is invalid");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException exception) {
        return errorResponse(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Invalid email or password"
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedException(Exception exception) {
        logger.error("Unexpected error while handling request", exception);
        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "InternalServerError",
                "An unexpected error occurred"
        );
    }

    private ResponseEntity<Map<String, String>> errorResponse(
            HttpStatus status,
            String error,
            String message) {
        return ResponseEntity.status(status)
                .body(Map.of("error", error, "message", message));
    }

    @ExceptionHandler(UserRegistrationException.class)
    public ResponseEntity<String> handleUserRegistrationException(UserRegistrationException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(PurchaseException.class)
    public ResponseEntity<Map<String, String>> handlePurchaseException(
            PurchaseException exception
    ) {
        return errorResponse(
                exception.getStatus(),
                exception.getError(),
                exception.getMessage()
        );
    }
}
