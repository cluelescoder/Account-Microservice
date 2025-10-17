Feature: Update Account Balance

  In order to manage customer accounts
  As an authorized user or service
  I want to update the account balance with proper authentication

  Scenario: Successfully update account balance with a valid API key
    Given an existing account with ID 123 and customer ID 456
    And I provide a valid API key "valid-api-key"
    When I update the account balance for account 123 to 1000.0 using authorization header "Bearer token-containing-456"
    Then the response status should be 200
    And the response message should be "Account balance updated successfully."

  Scenario: Successfully update account balance with a valid token when no API key is provided
    Given an existing account with ID 123 and customer ID 456
    And I do not provide an API key
    When I update the account balance for account 123 to 1500.0 using authorization header "Bearer token-containing-456"
    Then the response status should be 200
    And the response message should be "Account balance updated successfully."

  Scenario: Fail to update balance when account does not exist
    Given no account exists with ID 999
    When I update the account balance for account 999 to 1000.0 using authorization header "Bearer token-containing-123"
    Then the response status should be 404
    And the response message should be "Account not found with ID: 999"

  Scenario: Fail to update balance due to customer ID mismatch in token
    Given an existing account with ID 123 and customer ID 456
    And I do not provide an API key
    When I update the account balance for account 123 to 2000.0 using authorization header "Bearer token-containing-789"
    Then the response status should be 403
    And the response message should be "Access denied: Customer ID mismatch."

  Scenario: Fail to update balance with an Invalid authorization token
    Given an existing account with ID 123 and customer ID 456
    And I do not provide an API key
    When I update the account balance for account 123 to 1200.0 using authorization header "Bearer invalid-token"
    Then the response status should be 403
    And the response message should be "Access denied: Customer ID mismatch."

  Scenario: Fail to update balance when authorization header is missing
    Given an existing account with ID 123 and customer ID 456
    And I do not provide an API key
    When I update the account balance for account 123 to 1300.0 using authorization header ""
    Then the response status should be 400
    And the response message should contain "Error updating account balance:"

  Scenario: Successfully update account balance with an empty API key
    Given an existing account with ID 123 and customer ID 456
    And I provide a valid API key ""
    When I update the account balance for account 123 to 1400.0 using authorization header "Bearer token-containing-456"
    Then the response status should be 200
    And the response message should be "Account balance updated successfully."

  Scenario: Fail to update when an internal service error "Service temporarily unavailable" occurs while updating the account balance
    Given an existing account with ID 123 and customer ID 456
    And I provide a valid API key "valid-api-key"
    When I update the account balance for account 123 to 1000.0 using authorization header "Bearer token-containing-456" with service error
    Then the response status should be 400
    And the response message should contain "Error updating account balance:"
