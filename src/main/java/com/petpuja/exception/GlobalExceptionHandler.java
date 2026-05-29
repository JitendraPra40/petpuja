
package com.petpuja.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {


    // Unauthorized Access
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<String> handleUnauthorized(
            UnauthorizedException ex) {

        return new ResponseEntity<>(
                ex.getMessage(),
                HttpStatus.UNAUTHORIZED
        );
    }

    // Bad Request
    @ExceptionHandler(
            BadRequestException.class)
    public ResponseEntity<ApiError>
    handleBadRequest(
            BadRequestException ex) {

        return ResponseEntity.badRequest()
                .body(
                        ApiError.builder()
                                .timestamp(
                                        LocalDateTime.now())
                                .status(400)
                                .error("BAD_REQUEST")
                                .message(ex.getMessage())
                                .build()
                );
    }

    // Payment Failed
    @ExceptionHandler(PaymentFailedException.class)
    public ResponseEntity<String> handlePaymentFailed(
            PaymentFailedException ex) {

        return new ResponseEntity<>(
                ex.getMessage(),
                HttpStatus.PAYMENT_REQUIRED
        );
    }

    // Order Not Found
    @ExceptionHandler(
            ResourceNotFoundException.class)
    public ResponseEntity<ApiError>
    handleNotFound(
            ResourceNotFoundException ex) {

        return ResponseEntity.status(
                        HttpStatus.NOT_FOUND)
                .body(
                        ApiError.builder()
                                .timestamp(
                                        LocalDateTime.now())
                                .status(404)
                                .error("NOT_FOUND")
                                .message(ex.getMessage())
                                .build()
                );
    }

    // User Not Found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(
            UserNotFoundException ex) {

        return new ResponseEntity<>(
                ex.getMessage(),
                HttpStatus.NOT_FOUND
        );
    }

    // Menu Item Not Found
    @ExceptionHandler(MenuItemNotFoundException.class)
    public ResponseEntity<String> handleMenuItemNotFound(
            MenuItemNotFoundException ex) {

        return new ResponseEntity<>(
                ex.getMessage(),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(
            MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError>
    handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors =
                new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()));

        return ResponseEntity.badRequest()
                .body(
                        ApiError.builder()
                                .timestamp(
                                        LocalDateTime.now())
                                .status(400)
                                .error("VALIDATION_ERROR")
                                .validationErrors(errors)
                                .build()
                );
    }

    // Generic Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGlobalException(
            Exception ex) {

        return new ResponseEntity<>(
                "Internal Server Error : "
                        + ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
