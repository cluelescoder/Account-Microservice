package com.lloyds.account.service;

import com.lloyds.account.dto.response.AccountDTO;
import com.lloyds.account.dto.response.CreditCardAccountDTO;
import com.lloyds.account.exception.AccountNotFoundException;
import com.lloyds.account.exception.CustomerNotFoundException;
import com.lloyds.account.dto.response.AccountOverviewDTO;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Service interface for managing account-related operations.
 * This interface defines methods for retrieving account details.
 */
public interface AccountService {

    List<AccountOverviewDTO> getAccountDetailsByCustomerId(Long customerId);
    /**
     * Fetches credit card account details for a given account ID.
     * This method retrieves an Account, validates it, then fetches the corresponding CreditCardAccount and Customer information.
     * The result is returned as a CreditCardAccountDTO.
     *
     * @param accountId The unique identifier of the account whose credit card details are to be fetched.
     * @return A {@link CreditCardAccountDTO} object containing the details of the credit card account.
     * @throws AccountNotFoundException if the account or the credit card account is not found.
     * @throws CustomerNotFoundException if the customer details cannot be fetched.
     */
    CreditCardAccountDTO getCreditCardAccountDetailsByAccountId(Long accountId);

    /**
    * Fetches Account details for a given account ID.
    * This method retrieves an Account, validates it, then fetches the corresponding Account and Customer information.
    * The result is returned as a AccountDTO.
    */
    AccountDTO getAccountDetailsById(Long id);

    ResponseEntity<String> updateAccountBalance(Long accountId, double newBalance, String authorizationHeader, String apiKey);
}
