package com.lloyds.account.exception;

import com.lloyds.account.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> buildResponseEntity(String error, String message, HttpStatus status) {
        ErrorResponse response = ErrorResponse.builder()
                .error(error)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAccountNotFoundException(AccountNotFoundException ex) {
        log.error("AccountNotFoundException: {}", ex.getMessage());
        return buildResponseEntity("Account Not Found", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CreditCardAccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCreditCardAccountNotFoundException(CreditCardAccountNotFoundException ex) {
        log.error("CreditCardAccountNotFoundException: {}", ex.getMessage());
        return buildResponseEntity("Credit Card Account Not Found", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFoundException(CustomerNotFoundException ex) {
        log.error("CustomerNotFoundException: {}", ex.getMessage());
        return buildResponseEntity("Customer Not Found", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handleNullPointerException(NullPointerException ex) {
        log.error("NullPointerException: {}", ex.getMessage(), ex);
        return buildResponseEntity("Null Pointer Exception",
                "A required object was null: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessException ex) {
        log.error("DataAccessException: {}", ex.getMessage(), ex);
        return buildResponseEntity("Database Access Error", ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("RuntimeException: {}", ex.getMessage(), ex);
        return buildResponseEntity("Runtime Exception",
                "An unexpected error occurred: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("Exception: {}", ex.getMessage(), ex);
        return buildResponseEntity("Unexpected Error",
                "An unexpected error occurred: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(JWTTokenNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleJWTTokenNotFoundException(JWTTokenNotFoundException ex) {
        log.error("JWT Token not found: {}", ex.getMessage(), ex);
        return buildResponseEntity("Unauthorized Access",
                "JWT token is missing or invalid: " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DataSecurityException.class)
    public ResponseEntity<ErrorResponse> handleDataSecurityException(DataSecurityException ex) {
        log.error("DataSecurityException: {}", ex.getMessage(), ex);
        return buildResponseEntity("DataSecurity Error",
                "Data Security Exception: " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(FeignClientException.class)
    public ResponseEntity<ErrorResponse> handleFeignException(FeignClientException ex) {
        log.error("FeignException: {}", ex.getMessage(), ex);
        return buildResponseEntity("Feign Exception Error",
                "Feign Exception: " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

}