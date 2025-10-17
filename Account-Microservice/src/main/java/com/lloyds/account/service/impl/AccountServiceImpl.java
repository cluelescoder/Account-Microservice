package com.lloyds.account.service.impl;

import com.lloyds.account.dto.response.AccountDTO;
import com.lloyds.account.dto.response.AccountOverviewDTO;
import com.lloyds.account.dto.response.CreditCardAccountDTO;
import com.lloyds.account.exception.AccountNotFoundException;
import com.lloyds.account.exception.CreditCardAccountNotFoundException;
import com.lloyds.account.exception.CustomerNotFoundException;
import com.lloyds.account.exception.DataSecurityException;
import com.lloyds.account.exception.FeignClientException;
import com.lloyds.account.feign.CustomerInterface;
import com.lloyds.account.entity.Account;
import com.lloyds.account.entity.CreditCardAccount;
import com.lloyds.account.dto.response.CustomerDTO;
import com.lloyds.account.repository.AccountRepository;
import com.lloyds.account.repository.CreditCardAccountRepository;
import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.service.AccountService;
import com.lloyds.account.util.AES256Utils;
import com.lloyds.account.util.APIKeyValidator;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the AccountService interface.
 * This service provides the business logic for handling account-related operations,
 * such as fetching account details and customer information.
 *
 * @see AccountService - The service for account operations
 */
@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerInterface customerFeignClient;
    private final CreditCardAccountRepository creditCardAccountRepository;
    private final APIKeyValidator apiKeyValidator;
    private final JwtUtil jwtUtil;
    private final AES256Utils aes256Utils;

    public AccountServiceImpl(AccountRepository accountRepository, CustomerInterface customerFeignClient , CreditCardAccountRepository creditCardAccountRepository, APIKeyValidator apiKeyValidator, JwtUtil jwtUtil, AES256Utils aes256Utils) {
        this.accountRepository = accountRepository;
        this.customerFeignClient = customerFeignClient;
        this.creditCardAccountRepository=creditCardAccountRepository;
        this.apiKeyValidator = apiKeyValidator;
        this.jwtUtil = jwtUtil;
        this.aes256Utils=aes256Utils;
    }

    /**
     * Fetches credit card account details for a given account ID.
     * This method retrieves an Account, validates it, then fetches the corresponding CreditCardAccount and Customer information.
     * The result is returned as a CreditCardAccountDTO.
     *
     * @return CreditCardAccountDTO containing account, credit card, and customer details.
     * @throws AccountNotFoundException if the account or the credit card account is not found.
     * @throws CustomerNotFoundException if the customer details cannot be fetched.
     */

    private List<Account> getAccountsByCustomerId(Long customerId) {
        log.info("Fetching accounts for customer ID: {}", customerId);
        return accountRepository.findByCustomerId(customerId);
    }

    private Optional<CreditCardAccount> getCreditCardAccountByAccountId(Long accountId) {
        log.info("Fetching credit card account by account ID: {}", accountId);
        return creditCardAccountRepository.findByAccountId(accountId)
                .or(() -> {
                    log.warn("No credit card account found for account ID: {}", accountId);
                    return Optional.empty();
                });
    }

    public CreditCardAccountDTO getCreditCardAccountDetailsByAccountId(Long accountId) {
        log.info("Fetching Credit Card Account details for accountId: {}", accountId);

        try {
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(() ->{
                        log.error("Account not found for accountId: {}", accountId);
                        return new AccountNotFoundException("Account not found for ID: " + accountId);
                    });
            CreditCardAccount creditCardAccount = creditCardAccountRepository.findByAccountId(accountId)
                    .orElseThrow(() ->{
                        log.error("Credit Card Account not found for accountId: {}", accountId);
                        return new CreditCardAccountNotFoundException("Credit Card Account not found for accountId: " + accountId);
                    });

            CustomerDTO customerDTO = fetchCustomerDetails(account.getCustomerId());
            return new CreditCardAccountDTO(decryptAccountData(account), customerDTO, decryptCreditCardAccountData(creditCardAccount));

        } catch (AccountNotFoundException | CreditCardAccountNotFoundException ex) {
            log.error("Account Not found for accountId: {}. Exception: {}", accountId, ex.getMessage());
            throw ex;
        } catch (CustomerNotFoundException ex){
            log.error("Customer Not found for accountId: {}. Exception: {}", accountId, ex.getMessage());
            throw ex;
        }
    }

    public AccountDTO getAccountDetailsById(Long id) {
        log.info("Fetching account details for ID: {}", id);
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Account not found for ID: {}", id);
                    return new AccountNotFoundException("Account not found for ID: " + id);
                });
        CustomerDTO customerDTO = fetchCustomerDetails(account.getCustomerId());
        log.info("Customer details retrieved successfully for customerId: {}", account.getCustomerId());

        return new AccountDTO(decryptAccountData(account), customerDTO);
    }

    @Override
    public List<AccountOverviewDTO> getAccountDetailsByCustomerId(Long customerId) {
        log.info("Fetching account details for customer ID: {}", customerId);

        List<Account> accounts = getAccountsByCustomerId(customerId);
        if (accounts.isEmpty()) {
            log.warn("No accounts found for customer ID: {}", customerId);
            throw new AccountNotFoundException("No accounts found for customer ID: " + customerId);
        }

        return accounts.stream().map(account -> {
            if (account.getAccountType().getTypeName().equalsIgnoreCase("Credit Card")) {
                CreditCardAccount creditCardAccount = getCreditCardAccountByAccountId(account.getId())
                        .orElseThrow(() -> new AccountNotFoundException("Credit Card Account not found for accountId: " + account.getId()));
                return new AccountOverviewDTO(decryptAccountData(account),creditCardAccount);
            } else {
                return new AccountOverviewDTO(decryptAccountData(account));
            }
        }).collect(Collectors.toList());
    }

    /**
     *  Fetch customer details via Feign client.
     *  * If the customer is not found or there is a connectivity issue with the external service, appropriate errors are logged.
     */
    CustomerDTO fetchCustomerDetails(Long customerId) {
        log.info("Fetching customer details for customerId: {}", customerId);
        try {
            ResponseEntity<CustomerDTO> response = customerFeignClient.getCustomerById(customerId);
            if (response == null || response.getBody() == null) {
                log.error("Customer not found for customerId: {}", customerId);
                throw new CustomerNotFoundException("Customer not found for customerId: " + customerId);
            }
            return response.getBody();

        } catch (CustomerNotFoundException | FeignException.NotFound ex) {
            log.error("Customer not found for customerId: {}. FeignException: {}", customerId, ex.getMessage());
            throw new CustomerNotFoundException("Customer not found for customerId: " + customerId);
        } catch (FeignException ex) {
            log.error("Error connecting to Customer Service for customerId: {}. FeignException: {}", customerId, ex.getMessage());
            throw new FeignClientException("Error fetching customer details for customerId: " + customerId);
        } catch (Exception ex) {
            log.error("Unexpected error occurred for customerId: {}. Exception: {}", customerId, ex.getMessage());
            throw new FeignClientException("An unexpected error occurred while fetching customer details");
        }
    }

    public ResponseEntity<String> updateAccountBalance(Long accountId, double newBalance, String authorizationHeader, String apiKey) {
        Optional<Account> accountOptional = accountRepository.findById(accountId);
        String token = authorizationHeader.replace("Bearer ", "");
        if (accountOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account not found with ID: " + accountId);
        }
        if(apiKey == null || !apiKeyValidator.isValidApiKey(apiKey)) {
            String customerIdFromToken = jwtUtil.extractId(token);
            Long customerIdFromTokenAsLong = Long.parseLong(customerIdFromToken);
            if (!accountOptional.get().getCustomerId().equals(customerIdFromTokenAsLong)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Customer ID mismatch.");
            }
        }

        Account account = accountOptional.get();
        account.setBalance(newBalance);
        accountRepository.save(account);

        return ResponseEntity.ok("Account balance updated successfully.");
    }

    Account decryptAccountData(Account account) {
        try {
            account.setAccountNumber(aes256Utils.aesDecrypt(account.getAccountNumber()));
            return account;
        } catch (Exception e) {
            throw new DataSecurityException("Error decrypting Account data for ID: " + account.getId());
        }
    }

    CreditCardAccount decryptCreditCardAccountData(CreditCardAccount creditCardAccount){
        try {
            creditCardAccount.setCreditCardNumber(aes256Utils.aesDecrypt(creditCardAccount.getCreditCardNumber()));
            return creditCardAccount;
        } catch (Exception e) {
            throw new DataSecurityException("Error decrypting Credit Card Account data for ID: " + creditCardAccount.getId());
        }
    }

}
