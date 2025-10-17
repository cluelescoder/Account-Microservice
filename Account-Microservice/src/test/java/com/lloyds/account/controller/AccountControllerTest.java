package com.lloyds.account.controller;

import com.lloyds.account.dto.response.AccountDTO;
import com.lloyds.account.dto.response.AccountOverviewDTO;
import com.lloyds.account.dto.response.CreditCardAccountDTO;
import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.service.impl.AccountServiceImpl;
import com.lloyds.account.util.APIKeyValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountServiceImpl accountServiceImpl;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AccountController accountController;

    @Mock
    private APIKeyValidator apiKeyValidator;

    private MockMvc mockMvc;

    private CreditCardAccountDTO mockCreditCardAccountDTO;
    private AccountDTO mockAccountDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();

        mockAccountDTO = new AccountDTO();
        mockAccountDTO.setCustomerId(12345L);
        mockAccountDTO.setAccountNumber("1234567891111111");

        mockCreditCardAccountDTO = new CreditCardAccountDTO();
        mockCreditCardAccountDTO.setCustomerId(12345L);
        mockCreditCardAccountDTO.setAccountNumber("1234567891111111");
    }

    @Test
    void getCreditCardAccountDetailsByAccountId_Success() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractId(token)).thenReturn("12345");
        when(accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L)).thenReturn(mockCreditCardAccountDTO);

        mockMvc.perform(get("/accounts/creditcards/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("1234567891111111"))
                .andExpect(jsonPath("$.customerId").value(12345));

        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getCreditCardAccountDetailsByAccountId(1L);
    }

    @Test
    void getCreditCardAccountDetailsByAccountId_CustomerIdMismatch() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractId(token)).thenReturn("99999");  // Mismatched customer ID
        when(accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L)).thenReturn(mockCreditCardAccountDTO);

        mockMvc.perform(get("/accounts/creditcards/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Customer ID mismatch."));

        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getCreditCardAccountDetailsByAccountId(1L);
    }

    @Test
    void getCreditCardAccountDetailsByAccountId_InvalidToken() throws Exception {
        String token = "invalid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractId(token)).thenThrow(new RuntimeException("Invalid token"));

        mockMvc.perform(get("/accounts/creditcards/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid token or access."));

        verify(jwtUtil, times(1)).extractId(token);
        verifyNoInteractions(accountServiceImpl);
    }

    @Test
    void getAccountById_Success() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractId(token)).thenReturn("12345");
        when(accountServiceImpl.getAccountDetailsById(1L)).thenReturn(mockAccountDTO);

        mockMvc.perform(get("/accounts/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber", equalTo("1234567891111111")));

        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getAccountDetailsById(1L);
    }

    @Test
    void getAccountById_CustomerIdMismatch() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractId(token)).thenReturn("99999");
        when(accountServiceImpl.getAccountDetailsById(1L)).thenReturn(mockAccountDTO);

        mockMvc.perform(get("/accounts/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Customer ID mismatch."));

        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getAccountDetailsById(1L);
    }

    @Test
    void testGetAccountsByCustomerId_Success() {
        String token = "validToken";
        String authorizationHeader = "Bearer " + token;
        Long customerId = 1L;
        AccountOverviewDTO accountOverviewDTO = new AccountOverviewDTO();
        List<AccountOverviewDTO> accountList = List.of(accountOverviewDTO);

        when(jwtUtil.extractId(token)).thenReturn(customerId.toString());
        when(accountServiceImpl.getAccountDetailsByCustomerId(customerId)).thenReturn(accountList);

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, "apiKey",0L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(accountList);
        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getAccountDetailsByCustomerId(customerId);
    }

    @Test
    void testGetAccountsByCustomerId_NoAccountsFound() {
        String token = "validToken";
        String authorizationHeader = "Bearer " + token;
        Long customerId = 1L;

        when(jwtUtil.extractId(token)).thenReturn(customerId.toString());
        when(accountServiceImpl.getAccountDetailsByCustomerId(customerId)).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, "apikey" , 0L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("No accounts found for the customer.");
        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getAccountDetailsByCustomerId(customerId);
    }

    @Test
    void testGetAccountsByCustomerId_InvalidToken() {
        String authorizationHeader = "Bearer invalidToken";

        when(jwtUtil.extractId(anyString())).thenThrow(new NumberFormatException("Invalid token"));

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, "apikey",0L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid token or access.");
        verify(jwtUtil, times(1)).extractId(anyString());
        verify(accountServiceImpl, never()).getAccountDetailsByCustomerId(anyLong());
    }

    @Test
    void testGetAccountsByCustomerId_UnexpectedError() {
        String token = "validToken";
        String authorizationHeader = "Bearer " + token;
        Long customerId = 1L;

        when(jwtUtil.extractId(token)).thenReturn(customerId.toString());
        when(accountServiceImpl.getAccountDetailsByCustomerId(customerId)).thenThrow(new RuntimeException("Unexpected error"));

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, "apikey", 0L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("An unexpected error occurred.");
        verify(jwtUtil, times(1)).extractId(token);
        verify(accountServiceImpl, times(1)).getAccountDetailsByCustomerId(customerId);
    }

    @Test
    void testUpdateAccountBalance_ValidRequest() throws Exception {
        Long accountId = 1L;
        double newBalance = 1000.0;
        String token = "validToken";
        String apiKey = "validApiKey";

        when(accountServiceImpl.updateAccountBalance(accountId, newBalance, "Bearer " + token, apiKey))
                .thenReturn(new ResponseEntity<>("Balance updated successfully", HttpStatus.OK));

        mockMvc.perform(put("/accounts/updateBalance/{accountId}", accountId)
                        .param("newBalance", String.valueOf(newBalance))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header("X-Service-API-Key", apiKey))
                .andExpect(status().isOk());
    }

    @Test
    void updateAccountBalance_Success() {
        Long accountId = 1L;
        double newBalance = 5000.0;
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;
        String apiKey = "test-api-key";

        when(accountServiceImpl.updateAccountBalance(accountId, newBalance, authorizationHeader, apiKey))
                .thenReturn(new ResponseEntity<>("Balance updated successfully", HttpStatus.OK));

        ResponseEntity<String> response = accountController.updateAccountBalance(accountId, newBalance, authorizationHeader, apiKey);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Balance updated successfully");
    }

    @Test
    void updateAccountBalance_Exception() {
        Long accountId = 1L;
        double newBalance = 5000.0;
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;
        String apiKey = "test-api-key";

        when(accountServiceImpl.updateAccountBalance(accountId, newBalance, authorizationHeader, apiKey))
                .thenThrow(new RuntimeException("Service error"));

        ResponseEntity<String> response = accountController.updateAccountBalance(accountId, newBalance, authorizationHeader, apiKey);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Error updating account balance: Service error");
    }

    @Test
    void getAccountById_ExceptionHandling() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        when(accountServiceImpl.getAccountDetailsById(1L)).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/accounts/1").header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid token or access."));

        verify(accountServiceImpl, times(1)).getAccountDetailsById(1L);
    }

    @Test
    void getAccountById_InvalidApiKey() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;
        String invalidApiKey = "invalid-api-key";

        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(12345L);

        when(jwtUtil.extractId(token)).thenReturn("67890");
        when(accountServiceImpl.getAccountDetailsById(1L)).thenReturn(accountDTO);
        when(apiKeyValidator.isValidApiKey(invalidApiKey)).thenReturn(false);

        mockMvc.perform(get("/accounts/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .header("X-Service-API-Key", invalidApiKey))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Customer ID mismatch."));

        verify(apiKeyValidator, times(1)).isValidApiKey(invalidApiKey);
        verify(jwtUtil, times(1)).extractId(token);
    }

    @Test
    void getAccountById_NullApiKey() throws Exception {
        String token = "valid.jwt.token";
        String authorizationHeader = "Bearer " + token;

        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(12345L);

        when(jwtUtil.extractId(token)).thenReturn("67890");
        when(accountServiceImpl.getAccountDetailsById(1L)).thenReturn(accountDTO);

        mockMvc.perform(get("/accounts/1")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied: Customer ID mismatch."));

        verify(apiKeyValidator, never()).isValidApiKey(any());
        verify(jwtUtil, times(1)).extractId(token);
    }

    @Test
    void testApiKeyNullOrInvalid() {
        Long accountId = 1L;
        String authorizationHeader = "Bearer validToken";
        String invalidApiKey = "invalidKey";
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(123L);

        when(accountServiceImpl.getAccountDetailsById(accountId)).thenReturn(accountDTO);
        when(apiKeyValidator.isValidApiKey(invalidApiKey)).thenReturn(false);
        when(jwtUtil.extractId("validToken")).thenReturn("456");

        ResponseEntity<?> response = accountController.getAccountById(accountId, authorizationHeader, invalidApiKey);

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN),
                () -> assertThat(response.getBody()).isEqualTo("Access denied: Customer ID mismatch.")
        );
    }

    @Test
    void testApiKeyIsNull() {
        // Given
        Long accountId = 1L;
        String authorizationHeader = "Bearer validToken";
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(123L);

        when(accountServiceImpl.getAccountDetailsById(accountId)).thenReturn(accountDTO);
        when(jwtUtil.extractId("validToken")).thenReturn("456"); // Token has a different customer ID

        ResponseEntity<?> response = accountController.getAccountById(accountId, authorizationHeader, null);

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN),
                () -> assertThat(response.getBody()).isEqualTo("Access denied: Customer ID mismatch.")
        );
    }

    @Test
    void testApiKeyIsInvalid() {
        Long accountId = 1L;
        String authorizationHeader = "Bearer validToken";
        String invalidApiKey = "invalidKey";
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(123L);

        when(accountServiceImpl.getAccountDetailsById(accountId)).thenReturn(accountDTO);
        when(apiKeyValidator.isValidApiKey(invalidApiKey)).thenReturn(false); // API key is invalid
        when(jwtUtil.extractId("validToken")).thenReturn("456"); // Token has a different customer ID

        ResponseEntity<?> response = accountController.getAccountById(accountId, authorizationHeader, invalidApiKey);

        assertAll(
                () -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN),
                () -> assertThat(response.getBody()).isEqualTo("Access denied: Customer ID mismatch.")
        );
    }

    @Test
    void testValidApiKeyWithCustomerID() {
        String validApiKey = "valid-api-key";
        Long customerId = 12345L;
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setCustomerId(customerId);

        when(apiKeyValidator.isValidApiKey(validApiKey)).thenReturn(true);
        when(accountServiceImpl.getAccountDetailsById(1L)).thenReturn(accountDTO);

        ResponseEntity<?> response = accountController.getAccountById(1L, "Bearer validToken", validApiKey);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(accountDTO);

        verify(apiKeyValidator, times(1)).isValidApiKey(validApiKey);
        verify(accountServiceImpl, times(1)).getAccountDetailsById(1L);
    }

    @Test
    void testGetAccountsByCustomerId_WithApiKey_Success() {
        String authorizationHeader = "Bearer validToken";
        String validApiKey = "valid-api-key";
        Long customerId = 1L;
        AccountOverviewDTO accountOverviewDTO = new AccountOverviewDTO();
        List<AccountOverviewDTO> accountList = List.of(accountOverviewDTO);

        when(apiKeyValidator.isValidApiKey(validApiKey)).thenReturn(true);
        when(accountServiceImpl.getAccountDetailsByCustomerId(customerId)).thenReturn(accountList);

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, validApiKey, customerId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(accountList);
        verify(apiKeyValidator, times(1)).isValidApiKey(validApiKey);
        verify(accountServiceImpl, times(1)).getAccountDetailsByCustomerId(customerId);
    }

    @Test
    void testGetAccountsByCustomerId_WithValidApiKey_ButMissingCustomerId() {
        String authorizationHeader = "Bearer validToken";
        String validApiKey = "valid-api-key";

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, validApiKey, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid token or access.");
        verify(apiKeyValidator, times(1)).isValidApiKey(validApiKey);
        verifyNoInteractions(accountServiceImpl);
    }

    @Test
    void testGetAccountsByCustomerId_WithValidToken_Success() {
        String authorizationHeader = "Bearer validToken";
        Long customerIdFromToken = 12345L;
        AccountOverviewDTO accountOverviewDTO = new AccountOverviewDTO();
        List<AccountOverviewDTO> accountList = List.of(accountOverviewDTO);

        when(jwtUtil.extractId("validToken")).thenReturn("12345");
        when(accountServiceImpl.getAccountDetailsByCustomerId(customerIdFromToken)).thenReturn(accountList);

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, null, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(accountList);
        verify(jwtUtil, times(1)).extractId("validToken");
        verify(accountServiceImpl, times(1)).getAccountDetailsByCustomerId(customerIdFromToken);
    }

    @Test
    void testGetAccountsByCustomerId_MissingAuthorizationHeader() {
        String validApiKey = "valid-api-key";
        Long customerId = 1L;

        ResponseEntity<?> response = accountController.getAccountsByCustomerId(null, validApiKey, customerId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("An unexpected error occurred.");
        verifyNoInteractions(accountServiceImpl);
    }

    @Test
    void testGetAccountsByCustomerIds_WithValidApiKey_ButMissingCustomerId() {
        String authorizationHeader = "Bearer validToken";
        String validApiKey = "valid-api-key";

        when(apiKeyValidator.isValidApiKey(validApiKey)).thenReturn(true);
        ResponseEntity<?> response = accountController.getAccountsByCustomerId(authorizationHeader, validApiKey, null);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Customer ID is required when using API Key.");

        verify(apiKeyValidator, times(1)).isValidApiKey(validApiKey);
        verifyNoInteractions(accountServiceImpl);
    }

}
