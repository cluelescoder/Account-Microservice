Feature: Payee Management

  Background:
    Given a customer with ID "12345" has registered payees
    And an valid JWT token

  Scenario: When the customer requests their payee details with a valid JWT token for customer ID "12345"
    When the customer requests their payee details with a valid JWT token
    Then the system should return a list of payee details

  Scenario: Retrieve payee details with an invalid token
    Given an invalid JWT token
    When the customer requests their payee details
    Then the system should return an unauthorized error

  Scenario: Retrieve payee details when no payees exist
    Given a customer with ID "67890" has no registered payees
    When the customer requests their payee details with a valid JWT token
    Then the system should return an empty list

  Scenario: Add payee with invalid account details
    Given the customer provides an invalid payee account number
    When the customer tries to add a new payee
    Then the system should return a "Invalid account details" error

  Scenario: Add a duplicate payee
    Given the customer has a registered payee with account number "111222333"
    When the customer tries to add the same payee again
    Then the system should return a "Payee already exists" error

  Scenario: Update payee details with invalid data
    Given the customer has a registered payee with account number "111222333"
    And the customer provides an invalid account number
    When the customer tries to update the payee
    Then the system should return an "Invalid account details" error

  Scenario: Update a payee not owned by the customer
    Given a payee belonging to another customer with account number "777888999"
    When the customer tries to update this payee
    Then the system should return an "Unauthorized operation" error

  Scenario: Delete a non-existing payee
    Given a customer with ID "12345" has no registered payee with account number "999888777"
    When the customer tries to delete this payee
    Then the system should return a "Payee not found" error

  Scenario: Successfully delete a payee
    Given a customer with ID "12345" has a registered payee with account number "111222333"
    When the customer deletes this payee
    Then the system should confirm successful deletion

  Scenario: Successfully update payee details
    Given a customer with ID "12345" has a registered payee with account number "111222333"
    And the customer provides valid updated details
    When the customer updates the payee information
    Then the system should confirm successful update
