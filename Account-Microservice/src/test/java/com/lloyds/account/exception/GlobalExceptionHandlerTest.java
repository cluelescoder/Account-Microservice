package com.lloyds.account.exception;

import com.lloyds.account.dto.response.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleAccountNotFoundException() {
        AccountNotFoundException ex = new AccountNotFoundException("Account not found");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleAccountNotFoundException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Account Not Found"),
                () -> assertThat(body.getMessage()).isEqualTo("Account not found")
        );
    }

    @Test
    void testHandleCreditCardNotFoundException() {
        CreditCardAccountNotFoundException ex = new CreditCardAccountNotFoundException("Credit Card Account not found");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleCreditCardAccountNotFoundException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Credit Card Account Not Found"),
                () -> assertThat(body.getMessage()).isEqualTo("Credit Card Account not found")
        );
    }

    @Test
    void testHandleCustomerNotFoundException() {
        CustomerNotFoundException ex = new CustomerNotFoundException("Customer not found");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleCustomerNotFoundException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Customer Not Found"),
                () -> assertThat(body.getMessage()).isEqualTo("Customer not found")
        );
    }

    @Test
    void testHandleNullPointerException() {
        NullPointerException ex = new NullPointerException("Null value");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleNullPointerException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Null Pointer Exception"),
                () -> assertThat(body.getMessage()).isEqualTo("A required object was null: Null value")
        );
    }

    @Test
    void testHandleDataAccessException() {
        DataAccessException ex = new DataAccessException("Database error") {};
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDataAccessException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Database Access Error"),
                () -> assertThat(body.getMessage()).isEqualTo("Database error")
        );
    }

    @Test
    void testHandleRuntimeException() {
        RuntimeException ex = new RuntimeException("Runtime error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleRuntimeException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Runtime Exception"),
                () -> assertThat(body.getMessage()).isEqualTo("An unexpected error occurred: Runtime error")
        );
    }

    @Test
    void testHandleException() {
        Exception ex = new Exception("General error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Unexpected Error"),
                () -> assertThat(body.getMessage()).isEqualTo("An unexpected error occurred: General error")
        );
    }

    @Test
    void testHandleJWTTokenNotFoundException() {
        JWTTokenNotFoundException ex = new JWTTokenNotFoundException("JWT Token not found error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleJWTTokenNotFoundException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Unauthorized Access"),
                () -> assertThat(body.getMessage()).isEqualTo("JWT token is missing or invalid: JWT Token not found error")
        );
    }

    @Test
    void testHandleDataSecurityException() {
        DataSecurityException ex = new DataSecurityException("Data Security error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDataSecurityException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("DataSecurity Error"),
                () -> assertThat(body.getMessage()).isEqualTo("Data Security Exception: Data Security error")
        );
    }

    @Test
    void testHandleFeignException() {
        FeignClientException ex = new FeignClientException("Feign Exception error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleFeignException(ex);
        ErrorResponse body = response.getBody();

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED),
                () -> assertThat(body).isNotNull(),
                () -> assertThat(body.getError()).isEqualTo("Feign Exception Error"),
                () -> assertThat(body.getMessage()).isEqualTo("Feign Exception: Feign Exception error")
        );
    }
}
