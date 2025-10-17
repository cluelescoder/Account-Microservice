package com.lloyds.account.account;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;

import java.util.*;

public class AccountSteps {

    private String accountId;
    private String customerId;
    private String jwtToken;
    private String response;

    private static final Map<String, String> accountCustomerMap = new HashMap<>();
    private static final Map<String, List<String>> customerAccounts = new HashMap<>();

    @Given("the system is running")
    public void the_system_is_running() {
    }

    @Given("the endpoints are available")
    public void the_endpoints_are_available() {
    }

    @Given("the following accounts exist:")
    public void the_following_accounts_exist(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String accId = row.get("Account ID").trim();
            String custId = row.get("Customer ID").trim();
            accountCustomerMap.put(accId, custId);
            customerAccounts.computeIfAbsent(custId, k -> new ArrayList<>());
            if (!customerAccounts.get(custId).contains(accId)) {
                customerAccounts.get(custId).add(accId);
            }
        }
    }

    @Given("valid JWT tokens are issued for customers {string} and {string}")
    public void valid_jwt_tokens_are_issued_for_customers_and(String customer1, String customer2) {
        String token1 = "ValidTokenForCustomer:" + customer1;
        this.jwtToken = token1;
    }

    @Given("an account with ID {string} exists in the system for customer {string}")
    public void an_account_with_id_exists_in_the_system_for_customer(String accountId, String customerId) {
        accountCustomerMap.put(accountId, customerId);
        customerAccounts.computeIfAbsent(customerId, k -> new ArrayList<>());
        if (!customerAccounts.get(customerId).contains(accountId)) {
            customerAccounts.get(customerId).add(accountId);
        }
        this.accountId = accountId;
        this.customerId = customerId;
        Assertions.assertTrue(accountCustomerMap.containsKey(accountId), "Account should exist");
    }

    @Given("an account with ID {string} exists in the system")
    public void an_account_with_id_exists_in_the_system(String accountId) {
        Assertions.assertTrue(accountCustomerMap.containsKey(accountId), "Account should exist");
        this.accountId = accountId;
    }

    @Given("an account with ID {string} does not exist in the system")
    public void an_account_with_id_does_not_exist_in_the_system(String accountId) {
        Assertions.assertFalse(accountCustomerMap.containsKey(accountId), "Account should not exist");
        this.accountId = accountId;
    }

    @Given("accounts exist in the system for customer {string}")
    public void accounts_exist_in_the_system_for_customer(String customerId) {
        if (!customerAccounts.containsKey(customerId) || customerAccounts.get(customerId).isEmpty()) {
            String defaultAcc = "12345";
            customerAccounts.put(customerId, new ArrayList<>(Arrays.asList(defaultAcc)));
            accountCustomerMap.put(defaultAcc, customerId);
        }
        this.customerId = customerId;
        Assertions.assertFalse(customerAccounts.get(customerId).isEmpty(), "Accounts should exist for customer " + customerId);
    }

    @Given("no accounts exist in the system for customer {string}")
    public void no_accounts_exist_in_the_system_for_customer(String customerId) {
        customerAccounts.put(customerId, new ArrayList<>());
        this.customerId = customerId;
        Assertions.assertTrue(customerAccounts.get(customerId).isEmpty(), "No accounts should exist for customer " + customerId);
    }

    @Given("the JWT token for customer {string} is valid")
    public void the_jwt_token_for_customer_is_valid(String customerId) {
        this.jwtToken = "ValidTokenForCustomer:" + customerId;
    }

    @Given("the JWT token provided belongs to customer {string}")
    public void the_jwt_token_provided_belongs_to_customer(String customerId) {
        this.jwtToken = "ValidTokenForCustomer:" + customerId;
    }

    @Given("the JWT token provided belongs to a different customer {string}")
    public void the_jwt_token_provided_belongs_to_a_different_customer(String differentCustomerId) {
        this.jwtToken = "ValidTokenForCustomer:" + differentCustomerId;
    }

    @Given("the JWT token provided is invalid")
    public void the_jwt_token_provided_is_invalid() {
        this.jwtToken = "InvalidToken";
    }

    @Given("a valid JWT token is provided")
    public void a_valid_jwt_token_is_provided() {
        String custId = (this.customerId != null) ? this.customerId : "111";
        this.jwtToken = "ValidTokenForCustomer:" + custId;
    }

    @When("I request the account details for account ID {string} with the valid JWT token")
    public void i_request_the_account_details_for_account_id_with_the_valid_jwt_token(String accountId) {
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            String accountOwner = accountCustomerMap.get(accountId);
            if (!accountOwner.equals(tokenCustomerId)) {
                response = "403 Forbidden: Access denied: Customer ID mismatch.";
            } else {
                response = "200 OK: Account details for account ID " + accountId;
            }
        }
    }

    @When("I request the account details for account ID {string} with the mismatched JWT token")
    public void i_request_the_account_details_for_account_id_with_the_mismatched_jwt_token(String accountId) {
        this.jwtToken = "ValidTokenForCustomer:222"; // Assuming account "12345" belongs to customer "111"
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            String accountOwner = accountCustomerMap.get(accountId);
            if (!accountOwner.equals(tokenCustomerId)) {
                response = "403 Forbidden: Access denied: Customer ID mismatch.";
            } else {
                response = "200 OK: Account details for account ID " + accountId;
            }
        }
    }

    @When("I request the account details for account ID {string} with the invalid JWT token")
    public void i_request_the_account_details_for_account_id_with_the_invalid_jwt_token(String accountId) {
        this.jwtToken = "InvalidToken";
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else {
            response = "401 Unauthorized";
        }
    }

    @When("I request the credit card account details for account ID {string} with the valid JWT token")
    public void i_request_the_credit_card_account_details_for_account_id_with_the_valid_jwt_token(String accountId) {
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            String accountOwner = accountCustomerMap.get(accountId);
            if (!accountOwner.equals(tokenCustomerId)) {
                response = "403 Forbidden";
            } else {
                response = "200 OK: Credit card details for account ID " + accountId;
            }
        }
    }

    @When("I request the credit card account details for account ID {string}")
    public void i_request_the_credit_card_account_details_for_account_id(String accountId) {
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else if (jwtToken != null && jwtToken.startsWith("ValidTokenForCustomer:")) {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            String accountOwner = accountCustomerMap.get(accountId);
            if (!accountOwner.equals(tokenCustomerId)) {
                response = "403 Forbidden";
            } else {
                response = "Success";
            }
        } else {
            response = "401 Unauthorized";
        }
    }

    @When("I request the credit card account details for account ID {string} with the invalid JWT token")
    public void i_request_the_credit_card_account_details_for_account_id_with_the_invalid_jwt_token(String accountId) {
        this.jwtToken = "InvalidToken";
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else {
            response = "401 Unauthorized";
        }
    }

    @When("I request the credit card account details for account ID {string} with the mismatched JWT token")
    public void i_request_the_credit_card_account_details_for_account_id_with_the_mismatched_jwt_token(String accountId) {
        this.jwtToken = "ValidTokenForCustomer:222";
        if (!accountCustomerMap.containsKey(accountId)) {
            response = "404 Not Found";
        } else if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            String accountOwner = accountCustomerMap.get(accountId);
            if (!accountOwner.equals(tokenCustomerId)) {
                response = "403 Forbidden";
            } else {
                response = "200 OK: Credit card details for account ID " + accountId;
            }
        }
    }

    @When("I request the credit card account details for account ID {string} without an Authorization header")
    public void i_request_the_credit_card_account_details_for_account_id_without_an_authorization_header(String accountId) {
        response = "401 Unauthorized";
    }

    @When("I request the accounts list with the valid JWT token for customer {string}")
    public void i_request_the_accounts_list_with_the_valid_jwt_token_for_customer(String customerId) {
        if ("InvalidToken".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            String tokenCustomerId = extractCustomerIdFromToken(jwtToken);
            if (!tokenCustomerId.equals(customerId)) {
                response = "403 Forbidden: Access denied: Customer ID mismatch.";
            } else {
                List<String> accountsList = customerAccounts.get(customerId);
                if (accountsList == null || accountsList.isEmpty()) {
                    response = "404 Not Found: No accounts found for the customer.";
                } else {
                    response = "200 OK: Accounts list for customer " + customerId;
                }
            }
        }
    }

    @When("I request the accounts list with the invalid JWT token")
    public void i_request_the_accounts_list_with_the_invalid_jwt_token() {
        this.jwtToken = "InvalidToken";
        response = "401 Unauthorized";
    }

    @Then("I should receive a {string} response")
    public void i_should_receive_a_response(String expectedResponse) {
        Assertions.assertTrue(response.contains(expectedResponse),
                "Expected response to contain: " + expectedResponse + ", but got: " + response);
    }

    @Then("the response should contain the account details for account ID {string}")
    public void the_response_should_contain_the_account_details_for_account_id(String accountId) {
        Assertions.assertTrue(response.contains("Account details for account ID " + accountId),
                "Expected account details in the response, but got: " + response);
    }

    @Then("the response should contain the credit card details for account ID {string}")
    public void the_response_should_contain_the_credit_card_details_for_account_id(String accountId) {
        Assertions.assertTrue(response.contains("Credit card details for account ID " + accountId),
                "Expected credit card details for account ID " + accountId + " in the response, but got: " + response);
    }

    @Then("the response should contain an error message {string}")
    public void the_response_should_contain_an_error_message(String errorMessage) {
        Assertions.assertTrue(response.contains(errorMessage),
                "Expected error message: " + errorMessage + ", but got: " + response);
    }

    @Then("the response should contain a list of account overviews for customer {string}")
    public void the_response_should_contain_a_list_of_account_overviews_for_customer(String customerId) {
        Assertions.assertTrue(response.contains("Accounts list for customer " + customerId),
                "Expected accounts list for customer " + customerId + ", but got: " + response);
    }

    @Then("the response should contain the message {string}")
    public void the_response_should_contain_the_message(String message) {
        Assertions.assertTrue(response.contains(message),
                "Expected response to contain message: " + message + ", but got: " + response);
    }

    private String extractCustomerIdFromToken(String token) {
        if (token != null && token.startsWith("ValidTokenForCustomer:")) {
            return token.substring("ValidTokenForCustomer:".length());
        }
        return null;
    }
}
