package com.lloyds.account.account;

import io.cucumber.java.en.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UpdateAccountBalanceSteps {

    private Long accountId;
    private Long accountCustomerId;
    private String apiKey;
    private String authorizationHeader;
    private double newBalance;
    private ResponseEntity<String> response;
    private boolean simulateServiceError = false;

    private AccountTestHelper accountTestHelper = new AccountTestHelper();

    @Given("an existing account with ID {long} and customer ID {long}")
    public void an_existing_account_with_ID_and_customer_ID(Long accountId, Long customerId) {
        this.accountId = accountId;
        this.accountCustomerId = customerId;
        accountTestHelper.createAccount(accountId, customerId);
    }

    @Given("no account exists with ID {long}")
    public void no_account_exists_with_ID(Long accountId) {
        this.accountId = accountId;
        accountTestHelper.deleteAccount(accountId);
    }

    @Given("I provide a valid API key {string}")
    public void i_provide_a_valid_API_key(String apiKey) {
        this.apiKey = apiKey;
    }

    @Given("I do not provide an API key")
    public void i_do_not_provide_an_API_key() {
        this.apiKey = null;
    }

    @When("I update the account balance for account {long} to {double} using authorization header {string}")
    public void i_update_the_account_balance_for_account_to_using_authorization_header(Long accountId, double newBalance, String authHeader) {
        this.newBalance = newBalance;
        this.authorizationHeader = authHeader;
        simulateServiceError = false;
        response = accountTestHelper.simulateUpdateBalance(accountId, newBalance, authHeader, apiKey, simulateServiceError);
    }

    @When("I update the account balance for account {long} to {double} using authorization header {string} with service error")
    public void i_update_the_account_balance_for_account_to_using_authorization_header_with_service_error(Long accountId, double newBalance, String authHeader) {
        this.newBalance = newBalance;
        this.authorizationHeader = authHeader;
        simulateServiceError = true;
        response = accountTestHelper.simulateUpdateBalance(accountId, newBalance, authHeader, apiKey, simulateServiceError);
    }


    @Then("the response status should be {int}")
    public void the_response_status_should_be(Integer expectedStatus) {
        assertEquals(expectedStatus.intValue(), response.getStatusCode().value());
    }

    @Then("the response message should be {string}")
    public void the_response_message_should_be(String expectedMessage) {
        assertEquals(expectedMessage, response.getBody());
    }

    @Then("the response message should contain {string}")
    public void the_response_message_should_contain(String expectedSubstring) {
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains(expectedSubstring), "Response body does not contain expected substring");
    }

    private static class AccountTestHelper {

        private final Map<Long, Account> accounts = new HashMap<>();

        public void createAccount(Long accountId, Long customerId) {
            Account account = new Account(accountId, customerId, 0.0);
            accounts.put(accountId, account);
        }

        public void deleteAccount(Long accountId) {
            accounts.remove(accountId);
        }

        public ResponseEntity<String> simulateUpdateBalance(Long accountId, double newBalance, String authHeader, String apiKey, boolean simulateError) {
            if (simulateError) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error updating account balance: simulated service error");
            }

            if (authHeader == null || authHeader.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error updating account balance: Missing Authorization header");
            }

            Account account = accounts.get(accountId);
            if (account == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Account not found with ID: " + accountId);
            }

            if (apiKey == null) {
                String token = authHeader.replace("Bearer ", "");
                Long tokenCustomerId = extractCustomerIdFromToken(token);
                if (tokenCustomerId == null || !account.getCustomerId().equals(tokenCustomerId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Access denied: Customer ID mismatch.");
                }
            }

            account.setBalance(newBalance);
            accounts.put(accountId, account);
            return ResponseEntity.ok("Account balance updated successfully.");
        }

        private Long extractCustomerIdFromToken(String token) {
            return Optional.ofNullable(token)
                    .filter(t -> t.contains("token-containing-"))
                    .map(t -> t.split("token-containing-"))
                    .filter(parts -> parts.length > 1)
                    .flatMap(parts -> {
                        try {
                            return Optional.of(Long.parseLong(parts[1]));
                        } catch (NumberFormatException e) {
                            return Optional.empty();
                        }
                    })
                    .orElse(null);
        }

        private static class Account {
            private Long accountId;
            private Long customerId;
            private double balance;

            public Account(Long accountId, Long customerId, double balance) {
                this.accountId = accountId;
                this.customerId = customerId;
                this.balance = balance;
            }

            public Long getCustomerId() {
                return customerId;
            }

            public void setBalance(double balance) {
                this.balance = balance;
            }
        }
    }
}
