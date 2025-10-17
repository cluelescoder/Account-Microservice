Feature: Account API Endpoints

  # This feature validates all account-related endpoints, including:
  #   - Retrieving account details by account ID (GET /accounts/{id})
  #   - Retrieving credit card account details (GET /accounts/creditcards/{accountId})
  #   - Retrieving account overview details by customer (GET /accounts)
  #
  # Each scenario covers successful retrievals, error conditions such as unauthorized access,
  # invalid tokens, missing headers, and cases where the requested data does not exist.

  Background:
    Given the system is running
    And the endpoints are available
    And the following accounts exist:
      | Account ID | Customer ID |
      | 12345      | 111         |
      | 67890      | 222         |

    And valid JWT tokens are issued for customers "111" and "222"

  # --------------------------
  # Scenarios for GET /accounts/{id} (AccountDetails by Id)
  # --------------------------

  Scenario: Successfully retrieve account details by ID
    Given an account with ID "12345" exists in the system for customer "111"
    And the JWT token for customer "111" is valid
    When I request the account details for account ID "12345" with the valid JWT token
    Then I should receive a "200 OK" response
    And the response should contain the account details for account ID "12345"

  Scenario: Access denied when customer ID mismatch for account details
    Given an account with ID "12345" exists in the system for customer "111"
    And the JWT token provided belongs to customer "222"
    When I request the account details for account ID "12345" with the mismatched JWT token
    Then I should receive a "403 Forbidden" response
    And the response should contain an error message "Access denied: Customer ID mismatch."

  Scenario: Invalid JWT token for account details request
    Given an account with ID "12345" exists in the system
    And the JWT token provided is invalid
    When I request the account details for account ID "12345" with the invalid JWT token
    Then I should receive a "401 Unauthorized" response

  # --------------------------
  # Scenarios for GET /accounts/creditcards/{accountId} (CreditCardAccount Details by Id)
  # --------------------------

  Scenario: Successfully retrieve credit card account details
    Given an account with ID "12345" exists in the system for customer "111"
    And the JWT token for customer "111" is valid
    When I request the credit card account details for account ID "12345" with the valid JWT token
    Then I should receive a "200 OK" response
    And the response should contain the credit card details for account ID "12345"

  Scenario: Account ID not found for credit card details
    Given an account with ID "99999" does not exist in the system
    And a valid JWT token is provided
    When I request the credit card account details for account ID "99999" with the valid JWT token
    Then I should receive a "404 Not Found" response

  Scenario: Invalid JWT token for credit card details request
    Given an account with ID "12345" exists in the system
    And the JWT token provided is invalid
    When I request the credit card account details for account ID "12345" with the invalid JWT token
    Then I should receive a "401 Unauthorized" response

  Scenario: Missing Authorization header for credit card details request
    Given an account with ID "12345" exists in the system
    When I request the credit card account details for account ID "12345" without an Authorization header
    Then I should receive a "401 Unauthorized" response

  # --------------------------
  # Scenarios for GET /accounts (Accounts by Customer)
  # --------------------------

  Scenario: Successfully retrieve accounts for a customer
    Given accounts exist in the system for customer "111"
    And the JWT token for customer "111" is valid
    When I request the accounts list with the valid JWT token for customer "111"
    Then I should receive a "200 OK" response
    And the response should contain a list of account overviews for customer "111"

  Scenario: No accounts found for the customer
    Given no accounts exist in the system for customer "111"
    And the JWT token for customer "111" is valid
    When I request the accounts list with the valid JWT token for customer "111"
    Then I should receive a "404 Not Found" response
    And the response should contain the message "No accounts found for the customer."

  Scenario: Invalid JWT token for retrieving accounts list
    Given accounts exist in the system for customer "111"
    And the JWT token provided is invalid
    When I request the accounts list with the invalid JWT token
    Then I should receive a "401 Unauthorized" response
