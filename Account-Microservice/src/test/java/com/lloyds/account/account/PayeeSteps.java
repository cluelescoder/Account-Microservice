package com.lloyds.account.account;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PayeeSteps {
    private String customerId;
    private String jwtToken;
    private List<String> payeeList;
    private String response;
    private String payeeAccountNumber;
    private String payeeDetails;
    private String updateDetails;

    private final Map<String, List<String>> customerPayees = new HashMap<>();

    private static final String PAYEE_ALREADY_EXISTS = "Payee already exists";
    private static final String PAYEE_ADDED_SUCCESSFULLY = "Payee added successfully";

    @Given("a customer with ID {string} has registered payees")
    public void aCustomerWithIDHasRegisteredPayees(String customerId) {
        this.customerId = customerId;
        customerPayees.put(customerId, new ArrayList<>(List.of("Payee1", "Payee2", "Payee3")));
    }

    @Given("an valid JWT token")
    public void validJWTToken() {
        this.jwtToken = "valid_token";
    }

    @Given("an invalid JWT token")
    public void anInvalidJWTToken() {
        this.jwtToken = "invalid_token";
    }

    @Given("a customer with ID {string} has no registered payees")
    public void aCustomerWithIDHasNoRegisteredPayees(String customerId) {
        this.customerId = customerId;
        customerPayees.put(customerId, List.of());
    }

    @Given("a customer with ID {string} has a registered payee with account number {string}")
    public void aCustomerHasRegisteredPayee(String customerId, String payeeAccountNumber) {
        this.customerId = customerId;
        this.payeeAccountNumber = payeeAccountNumber;
        customerPayees.put(customerId, List.of(payeeAccountNumber));
    }

    @Given("a non-existent customer with ID {string}")
    public void aNonExistentCustomer(String customerId) {
        this.customerId = customerId;
    }

    @Given("a payee belonging to another customer with account number {string}")
    public void aPayeeBelongingToAnotherCustomer(String payeeAccountNumber) {
        this.payeeAccountNumber = payeeAccountNumber;
    }

    @Given("the customer provides valid payee details")
    public void theCustomerProvidesValidPayeeDetails() {
        this.payeeDetails = "Valid Payee Details";
    }

    @Given("the customer provides an invalid payee account number")
    public void theCustomerProvidesAnInvalidPayeeAccountNumber() {
        this.payeeDetails = "Invalid Account";
    }

    @Given("the customer provides valid updated details")
    public void theCustomerProvidesValidUpdatedDetails() {
        this.updateDetails = "Updated Payee Details";
    }

    @Given("the customer provides an invalid account number")
    public void theCustomerProvidesAnInvalidAccountNumber() {
        this.updateDetails = "Invalid Account";
    }

    @Given("the customer provides an expired JWT token")
    public void theCustomerProvidesAnExpiredJWTToken() {
        this.jwtToken = "expired_token";
    }

    @When("the customer requests their payee details with a valid JWT token")
    public void theCustomerRequestsTheirPayeeDetailsWithAValidJWTToken() {
        if (customerPayees.containsKey(customerId)) {
            payeeList = customerPayees.get(customerId);
            response = payeeList.isEmpty() ? "Empty List" : "Payee List Returned";
        } else {
            response = "404 Not Found";
        }
    }

    @When("the customer requests their payee details")
    public void theCustomerRequestsTheirPayeeDetails() {
        if ("invalid_token".equals(jwtToken)) {
            response = "401 Unauthorized";
        } else {
            payeeList = customerPayees.getOrDefault(customerId, List.of());
            response = payeeList.isEmpty() ? "Empty List" : "Payee List Returned";
        }
    }

    @Then("the system should return a list of payee details")
    public void theSystemShouldReturnAListOfPayeeDetails() {
        assertNotNull(payeeList);
        assertFalse(payeeList.isEmpty());
        assertEquals("Payee List Returned", response);
    }

    @Then("the system should return an unauthorized error")
    public void theSystemShouldReturnAnUnauthorizedError() {
        assertEquals("401 Unauthorized", response);
    }

    @Then("the system should return an empty list")
    public void theSystemShouldReturnAnEmptyList() {
        assertNotNull(payeeList);
        assertTrue(payeeList.isEmpty());
        assertEquals("Empty List", response);
    }

    @When("the customer adds a new payee")
    public void theCustomerAddsANewPayee() {
        if ("Invalid Account".equals(payeeDetails)) {
            response = "Invalid account details";
        } else if (customerPayees.getOrDefault(customerId, List.of()).contains(payeeAccountNumber)) {
            response = PAYEE_ALREADY_EXISTS;
        } else {
            List<String> payees = customerPayees.getOrDefault(customerId, new ArrayList<>());
            payees.add(payeeAccountNumber);
            customerPayees.put(customerId, payees);
            response = PAYEE_ADDED_SUCCESSFULLY;
        }
    }

    @When("the customer tries to add a new payee")
    public void theCustomerTriesToAddANewPayee() {
        theCustomerAddsANewPayee();
    }

    @When("the customer deletes this payee")
    public void theCustomerDeletesThisPayee() {
        if (customerPayees.containsKey(customerId)) {
            List<String> payees = new ArrayList<>(customerPayees.get(customerId));
            if (payees.contains(payeeAccountNumber)) {
                payees.remove(payeeAccountNumber);
                customerPayees.put(customerId, payees.isEmpty() ? List.of() : payees);
                response = "Payee deleted successfully";
            } else {
                response = "Payee not found";
            }
        } else {
            response = "Customer not found";
        }
    }

    @When("the customer tries to delete this payee")
    public void theCustomerTriesToDeleteThisPayee() {
        theCustomerDeletesThisPayee();
    }

    @When("the customer updates the payee information")
    public void theCustomerUpdatesThePayeeInformation() {
        if ("Invalid Account".equals(updateDetails)) {
            response = "Invalid account details";
        } else if (customerPayees.containsKey(customerId) && customerPayees.get(customerId).contains(payeeAccountNumber)) {
            response = "Payee updated successfully";
        } else {
            response = "Payee not found";
        }
    }

    @When("the customer tries to update the payee")
    public void theCustomerTriesToUpdateThePayee() {
        theCustomerUpdatesThePayeeInformation();
    }

    @When("the customer tries to update this payee")
    public void theCustomerTriesToUpdateThisPayee() {
        response = "Unauthorized operation";
    }

    @Then("the system should return a {string} error")
    public void theSystemShouldReturnAError(String expectedError) {
        assertEquals(expectedError, response);
    }

    @Then("the system should confirm successful payee addition")
    public void theSystemShouldConfirmSuccessfulPayeeAddition() {
        assertEquals(PAYEE_ADDED_SUCCESSFULLY, response);
    }

    @Then("the system should return a {string}")
    public void theSystemShouldReturnA(String expectedResponse) {
        assertEquals(expectedResponse, response);
    }

    @Then("the system should confirm successful deletion")
    public void theSystemShouldConfirmSuccessfulDeletion() {
        assertEquals("Payee deleted successfully", response);
    }

    @Then("the system should confirm successful update")
    public void theSystemShouldConfirmSuccessfulUpdate() {
        assertEquals("Payee updated successfully", response);
    }

    @Then("the system should return an authentication error")
    public void theSystemShouldReturnAnAuthenticationError() {
        assertEquals("401 Unauthorized", response);
    }

    @Given("a customer with ID {string}")
    public void aCustomerWithID(String customerId) {
        this.customerId = customerId;
    }

    @Given("a customer with ID {string} has no registered payee with account number {string}")
    public void aCustomerHasNoRegisteredPayee(String customerId, String payeeAccountNumber) {
        this.customerId = customerId;
        this.payeeAccountNumber = payeeAccountNumber;
        customerPayees.put(customerId, List.of());
    }

    @When("the customer tries to add the same payee again")
    public void theCustomerTriesToAddTheSamePayeeAgain() {
        List<String> payees = new ArrayList<>(customerPayees.getOrDefault(customerId, List.of()));
        if (payees.contains(payeeAccountNumber)) {
            response = PAYEE_ALREADY_EXISTS;
        } else {
            payees.add(payeeAccountNumber);
            customerPayees.put(customerId, payees);
            response = PAYEE_ADDED_SUCCESSFULLY;
        }
    }

    @Then("the system should return an {string} error")
    public void theSystemShouldReturnAnError(String expectedError) {
        assertEquals(expectedError, response);
    }

    @Given("the customer has a registered payee with account number {string}")
    public void theCustomerHasARegisteredPayeeWithAccountNumber(String payeeAccountNumber) {
        List<String> payees = customerPayees.getOrDefault(customerId, new ArrayList<>());
        payees.add(payeeAccountNumber);
        customerPayees.put(customerId, payees);
        this.payeeAccountNumber = payeeAccountNumber;
    }

}
