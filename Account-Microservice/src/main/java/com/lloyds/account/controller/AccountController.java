package com.lloyds.account.controller;

import com.lloyds.account.dto.response.AccountDTO;
import com.lloyds.account.dto.response.CreditCardAccountDTO;
import com.lloyds.account.exception.JWTTokenNotFoundException;
import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.service.AccountService;
import com.lloyds.account.util.APIKeyValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import com.lloyds.account.dto.response.AccountOverviewDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * Controller responsible for exposing API endpoints related to customer account operations.
 * This includes retrieving account details for a given customer ID.
 */

@Slf4j
@RestController
@RequestMapping("/accounts")
public class AccountController {


    private final AccountService accountService;
    private final JwtUtil jwtUtil;
    private final APIKeyValidator apiKeyValidator;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String INVALID_TOKEN_ACCESS="Invalid token or access.";

    @Autowired
    public AccountController(AccountService accountService, JwtUtil jwtUtil, APIKeyValidator apiKeyValidator) {
        this.accountService = accountService;
        this.jwtUtil = jwtUtil;
        this.apiKeyValidator = apiKeyValidator;

    }

    /**
     * Endpoint to retrieve account details by account ID.
     *
     * @param id Account ID
     * @return Account Details
     */


    @GetMapping("/{id}")
    public ResponseEntity<Object> getAccountById(@PathVariable Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader, @RequestHeader(value = "X-Service-API-Key", required = false) String apiKey) {
        try {
            String token = authorizationHeader.replace(BEARER_PREFIX, "");

            AccountDTO accountDTO = accountService.getAccountDetailsById(id);
            if(apiKey == null || !apiKeyValidator.isValidApiKey(apiKey)) {
                String customerIdFromToken = jwtUtil.extractId(token);
                Long customerIdFromTokenAsLong = Long.parseLong(customerIdFromToken);


                if (!accountDTO.getCustomerId().equals(customerIdFromTokenAsLong)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Customer ID mismatch.");
                }
            }

            return ResponseEntity.ok(accountDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(INVALID_TOKEN_ACCESS);
        }
    }
    /**
     * Endpoint to retrieve credit card account details for a given account ID.
     * JWT token is used for authorization, and the customer ID is validated against the account details.
     *
     * @param accountId the ID of the account whose credit card details are being fetched.
     * @param authorizationHeader the Authorization header containing the Bearer token.
     * @return ResponseEntity containing the credit card account details or an appropriate error status.
     */
    @GetMapping("/creditcards/{accountId}")
    public ResponseEntity<Object> getCreditCardAccountDetailsByAccountId(
            @PathVariable Long accountId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        log.info("Received request to fetch Credit Card details for accountId: {}", accountId);

        try {
            String token = authorizationHeader.replace(BEARER_PREFIX, "");
            String customerIdFromToken = jwtUtil.extractId(token);
            Long customerIdFromTokenAsLong = Long.parseLong(customerIdFromToken);
            CreditCardAccountDTO response = accountService.getCreditCardAccountDetailsByAccountId(accountId);

            if (!response.getCustomerId().equals(customerIdFromTokenAsLong)) {
                log.warn("Access denied: Customer ID mismatch for accountId: {}", accountId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Customer ID mismatch.");
            }
            log.info("Credit Card details fetched successfully for accountId: {}", accountId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Invalid token or unauthorized access: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(INVALID_TOKEN_ACCESS);
        }
    }
    /**
     * Endpoint to retrieve account details for a given customer ID.
     * JWT token is used for authorization, and the customer ID is validated against the account details.
     *
     * @param authorizationHeader the Authorization header containing the Bearer token.
     * @return ResponseEntity containing the list of account details or an appropriate error status.
     */
    @GetMapping()
    public ResponseEntity<Object> getAccountsByCustomerId(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestHeader(value = "X-Service-API-Key", required = false) String apiKey,
            @RequestParam(required = false) Long customerID) {
        log.info("Received request to fetch account details for customerId");
        try {
            Long customerIdFromTokenAsLong;
            if (apiKey != null && apiKeyValidator.isValidApiKey(apiKey)) {
                if (customerID == null) {
                    log.error("API Key is valid, but customerID is missing");
                    return ResponseEntity.badRequest().body("Customer ID is required when using API Key.");
                }
                customerIdFromTokenAsLong = customerID;
            } else {
                String token = authorizationHeader.replace(BEARER_PREFIX, "");
                String customerIdFromToken = jwtUtil.extractId(token);
                customerIdFromTokenAsLong = Long.parseLong(customerIdFromToken);
            }
            List<AccountOverviewDTO> accountOverviewDTOS = accountService.getAccountDetailsByCustomerId(customerIdFromTokenAsLong);
            if (accountOverviewDTOS.isEmpty()) {
                log.info("No accounts found for customerId: {}", customerIdFromTokenAsLong);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No accounts found for the customer.");
            }
            log.info("Account details fetched successfully for customerId: {}", customerIdFromTokenAsLong);
            return ResponseEntity.ok(accountOverviewDTOS);
        } catch (NumberFormatException e) {
            log.error("Invalid token: Unable to parse customer ID. Error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(INVALID_TOKEN_ACCESS);
        } catch (Exception e) {
            log.error("An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An unexpected error occurred.");
        }
    }

    @PutMapping("/updateBalance/{accountId}")
    public ResponseEntity<String> updateAccountBalance(
            @PathVariable Long accountId,
            @RequestParam double newBalance,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestHeader(value = "X-Service-API-Key", required = false) String apiKey
    ) {
        try {
            return accountService.updateAccountBalance(accountId, newBalance, authorizationHeader, apiKey);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating account balance: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}


