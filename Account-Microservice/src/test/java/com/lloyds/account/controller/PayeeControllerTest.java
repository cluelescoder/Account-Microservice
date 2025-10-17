package com.lloyds.account.controller;

import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.service.PayeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class PayeeControllerTest {

    @Mock
    private PayeeService payeeService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private PayeeController payeeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetPayeeDetailsForCustomer_ValidAuthorizationHeader() {
        String token = "validToken";
        String authorizationHeader = "Bearer " + token;
        String customerId = "123";
        Long customerIdAsLong = Long.parseLong(customerId);
        List<Map<String, String>> payeeDetails = Collections.singletonList(Collections.singletonMap("name", "John Doe"));

        when(jwtUtil.extractId(token)).thenReturn(customerId);
        when(payeeService.getPayeesForCustomer(customerIdAsLong)).thenReturn(payeeDetails);

        ResponseEntity<List<Map<String, String>>> response = payeeController.getPayeeDetailsForCustomer(authorizationHeader);

        assertAll(
                () -> assertEquals(200, response.getStatusCode().value(), "Status code should be 200"),
                () -> assertNotNull(response.getBody(), "Response body should not be null"),
                () -> assertEquals(1, response.getBody().size(), "Payee list should contain one entry"),
                () -> assertEquals("John Doe", response.getBody().get(0).get("name"), "Payee name should be 'John Doe'")
        );
    }

    @Test
    void testGetPayeeDetailsForCustomer_InvalidAuthorizationHeader() {
        String authorizationHeader = "InvalidHeader";
        try {
            payeeController.getPayeeDetailsForCustomer(authorizationHeader);
        } catch (Exception e) {
            assertThat(e).isInstanceOf(NumberFormatException.class);
        }
    }
}