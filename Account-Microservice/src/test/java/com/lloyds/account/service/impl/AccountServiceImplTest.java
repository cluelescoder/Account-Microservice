package com.lloyds.account.service.impl;

import com.lloyds.account.dto.response.AccountDTO;
import com.lloyds.account.dto.response.AccountOverviewDTO;
import com.lloyds.account.dto.response.CreditCardAccountDTO;
import com.lloyds.account.dto.response.CustomerDTO;
import com.lloyds.account.entity.AccountType;
import com.lloyds.account.entity.CreditCardAccount;
import com.lloyds.account.exception.AccountNotFoundException;
import com.lloyds.account.exception.CreditCardAccountNotFoundException;
import com.lloyds.account.exception.CustomerNotFoundException;
import com.lloyds.account.exception.FeignClientException;
import com.lloyds.account.feign.CustomerInterface;
import com.lloyds.account.entity.Account;
import com.lloyds.account.repository.AccountRepository;
import com.lloyds.account.repository.CreditCardAccountRepository;
import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.util.AES256Utils;
import com.lloyds.account.util.APIKeyValidator;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerInterface customerFeignClient;

    @Mock
    private CreditCardAccountRepository creditCardAccountRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private APIKeyValidator apiKeyValidator;

    @Mock
    private AES256Utils aes256Utils;


    private Account mockAccount;
    private CustomerDTO mockCustomerDTO;
    private CreditCardAccount mockCreditCardAccount;
    @InjectMocks
    private AccountServiceImpl accountServiceImpl;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setAccountNumber("ACC12345");
        mockAccount.setAccountType(new AccountType("Savings Account"));
        mockAccount.setRewardPoints(150);
        mockAccount.setBalance(1000.00);
        mockAccount.setCustomerId(12345L);
        mockAccount.setInterestRate(10.00);
        mockAccount.setInterestAccrued(10.00);
        mockAccount.setMaturityDate("26-02-2025");
        mockAccount.setDepositTerm(10);

        mockCustomerDTO = new CustomerDTO();
        mockCustomerDTO.setId(12345L);
        mockCustomerDTO.setFirstName("Kasireddy");
        mockCustomerDTO.setMiddleName("Sahrutha");
        mockCustomerDTO.setLastName("Reddy");

        mockCreditCardAccount = new CreditCardAccount();
        mockCreditCardAccount.setAccount(mockAccount);
        mockCreditCardAccount.setTotalCreditLimit(5000.00);
        mockCreditCardAccount.setAmountSpent(1500.00);
        mockCreditCardAccount.setAvailableCreditLimit(3500.00);
        mockCreditCardAccount.setMinimumAmountDue(100.00);
        mockCreditCardAccount.setPaymentDueDate(new Date());
        mockCreditCardAccount.setRewardPoints(50);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_AccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verifyNoInteractions(creditCardAccountRepository);
        verifyNoInteractions(customerFeignClient);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_CreditCardAccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.empty());

        assertThrows(CreditCardAccountNotFoundException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verify(creditCardAccountRepository, times(1)).findByAccountId(1L);
        verifyNoInteractions(customerFeignClient);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_CustomerNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(mockCreditCardAccount));
        when(customerFeignClient.getCustomerById(12345L)).thenThrow(new CustomerNotFoundException("Customer not found"));

        assertThrows(CustomerNotFoundException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verify(creditCardAccountRepository, times(1)).findByAccountId(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_FetchCustomerFeignException() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(mockCreditCardAccount));
        when(customerFeignClient.getCustomerById(12345L)).thenThrow(new RuntimeException("Feign client error"));

        assertThrows(RuntimeException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verify(creditCardAccountRepository, times(1)).findByAccountId(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_DataAccessException() {
        when(accountRepository.findById(1L)).thenThrow(new DataAccessException("Database error") {});

        assertThrows(RuntimeException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verifyNoInteractions(creditCardAccountRepository);
        verifyNoInteractions(customerFeignClient);
    }

    @Test
    void testGetCreditCardAccountDetailsByAccountId_UnexpectedException() {
        when(accountRepository.findById(1L)).thenThrow(new RuntimeException("Unexpected error"));

        assertThrows(RuntimeException.class, () -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L));

        verify(accountRepository, times(1)).findById(1L);
        verifyNoInteractions(creditCardAccountRepository);
        verifyNoInteractions(customerFeignClient);
    }

    @Test
    void testFetchCustomerDetails_NullResponse() {
        when(customerFeignClient.getCustomerById(12345L)).thenReturn(null);

        CustomerNotFoundException exception = assertThrows(CustomerNotFoundException.class,
                () -> accountServiceImpl.fetchCustomerDetails(12345L));

        assertTrue(exception.getMessage().contains("Customer not found for customerId: 12345"));
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void fetchCustomerDetails_success() {

        Long customerId = 12345L;
        when(customerFeignClient.getCustomerById(customerId)).thenReturn(ResponseEntity.ok(mockCustomerDTO));

        CustomerDTO result = accountServiceImpl.fetchCustomerDetails(customerId);

        assertNotNull(result);
        assertEquals(mockCustomerDTO, result);
        verify(customerFeignClient, times(1)).getCustomerById(customerId);
    }

    @Test
    void testGetAccountDetailsById_AccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountServiceImpl.getAccountDetailsById(1L));

        verify(accountRepository, times(1)).findById(1L);
        verifyNoInteractions(customerFeignClient);
    }

    @Test
    void AccountDetailsById_CustomerNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenThrow(FeignException.class);

        assertThrows(RuntimeException.class, () -> accountServiceImpl.getAccountDetailsById(1L));

        verify(accountRepository, times(1)).findById(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void testGetAccountDetailsById_FeignException() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenThrow(mock(FeignException.InternalServerError.class));

        FeignClientException exception = assertThrows(FeignClientException.class,
                () -> accountServiceImpl.getAccountDetailsById(1L));

        assertTrue(exception.getMessage().contains("Error fetching customer details for customerId: 12345"));
        verify(accountRepository, times(1)).findById(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void testGetAccountDetailsByCustomerId_NoAccounts() {
        Long customerId = 1L;

        when(accountRepository.findByCustomerId(customerId)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> accountServiceImpl.getAccountDetailsByCustomerId(customerId))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("No accounts found for customer ID: " + customerId);

        verify(accountRepository, times(1)).findByCustomerId(customerId);
    }

    @Test
    void testGetAccountDetailsByCustomerId_CreditCardAccountNotFound() {
        Long customerId = 1L;
        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("123456");
        AccountType accountType = new AccountType();
        accountType.setTypeName("Credit Card");
        account.setAccountType(accountType);

        when(accountRepository.findByCustomerId(customerId)).thenReturn(List.of(account));
        when(creditCardAccountRepository.findByAccountId(account.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountServiceImpl.getAccountDetailsByCustomerId(customerId))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("Credit Card Account not found for accountId: " + account.getId());

        verify(accountRepository, times(1)).findByCustomerId(customerId);
        verify(creditCardAccountRepository, times(1)).findByAccountId(account.getId());
    }

    @Test
    void shouldThrowExceptionWhenCreditCardAccountNotFound() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(creditCardAccountRepository.findByAccountId(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountServiceImpl.getCreditCardAccountDetailsByAccountId(accountId))
                .isInstanceOf(CreditCardAccountNotFoundException.class)
                .hasMessage("Credit Card Account not found for accountId: " + accountId);

        verify(creditCardAccountRepository).findByAccountId(accountId);
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotExistForBalanceUpdate() {
        Long accountId = 1L;
        double newBalance = 1000.00;
        String token = "Bearer valid_token";
        String apiKey = "valid_api_key";
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, newBalance, token, apiKey);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Account not found with ID: " + accountId, response.getBody());
    }

    @Test
    void shouldReturnNotFoundWhenNoAccountsExistForCustomer() {
        Long customerId = 9999L;
        when(accountRepository.findByCustomerId(customerId)).thenReturn(Collections.emptyList());
        assertThatThrownBy(() -> accountServiceImpl.getAccountDetailsByCustomerId(customerId))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("No accounts found for customer ID: " + customerId);

        verify(accountRepository, times(1)).findByCustomerId(customerId);
    }

    @Test
    void testFetchCustomerDetails_CustomerNotFound_NullResponse() {
        Long customerId = 1L;

        when(customerFeignClient.getCustomerById(customerId)).thenReturn(null);

        assertThatThrownBy(() -> accountServiceImpl.fetchCustomerDetails(customerId))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found for customerId: " + customerId);

        verify(customerFeignClient, times(1)).getCustomerById(customerId);
    }

    @Test
    void testFetchCustomerDetails_CustomerNotFound_EmptyBody() {
        Long customerId = 1L;

        ResponseEntity<CustomerDTO> emptyResponse = new ResponseEntity<>(null, HttpStatus.OK);
        when(customerFeignClient.getCustomerById(customerId)).thenReturn(emptyResponse);

        assertThatThrownBy(() -> accountServiceImpl.fetchCustomerDetails(customerId))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found for customerId: " + customerId);
        verify(customerFeignClient, times(1)).getCustomerById(customerId);
    }

    @Test
    void whenAccountNotFound_thenReturnsNotFound() {
        Long accountId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 500.0, "Bearer token", "valid-api-key");

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Account not found with ID: 1", response.getBody());
    }

    @Test
    void testNoAccountsFound() {
        Long customerId = 123L;

        when(accountRepository.findByCustomerId(customerId))
                .thenThrow(new AccountNotFoundException("No accounts found for customer ID: " + customerId));

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> accountServiceImpl.getAccountDetailsByCustomerId(customerId));

        assertEquals("No accounts found for customer ID: 123", exception.getMessage());
    }

    @Test
    void whenApiKeyInvalidAndCustomerIdMismatch_thenReturnsForbidden() {
        Long accountId = 1L;
        Account mockAccount = new Account();
        mockAccount.setCustomerId(123L);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));

        String token = "Bearer validToken";
        when(apiKeyValidator.isValidApiKey(any())).thenReturn(false);
        when(jwtUtil.extractId("validToken")).thenReturn("456");  // Customer ID from token is different

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 500.0, token, "invalid-api-key");

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Access denied: Customer ID mismatch.", response.getBody());
    }

    @Test
    void whenApiKeyValid_thenUpdatesBalanceSuccessfully() {
        Long accountId = 1L;
        Account mockAccount = new Account();
        mockAccount.setCustomerId(123L);
        mockAccount.setBalance(1000.0);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(apiKeyValidator.isValidApiKey("valid-api-key")).thenReturn(true);

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 500.0, "Bearer validToken", "valid-api-key");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Account balance updated successfully.", response.getBody());
        assertEquals(500.0, mockAccount.getBalance());
    }

    @Test
    void whenApiKeyNullAndCustomerIdMatches_thenUpdatesBalanceSuccessfully() {
        Long accountId = 1L;
        Account mockAccount = new Account();
        mockAccount.setCustomerId(123L);
        mockAccount.setBalance(1000.0);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(jwtUtil.extractId("validToken")).thenReturn("123");  // Matching customer ID

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 500.0, "Bearer validToken", null);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Account balance updated successfully.", response.getBody());
        assertEquals(500.0, mockAccount.getBalance());
    }

    @Test
    void whenApiKeyNullAndCustomerIdMismatch_thenReturnsForbidden() {
        Long accountId = 1L;
        Account mockAccount = new Account();
        mockAccount.setCustomerId(123L);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(jwtUtil.extractId("validToken")).thenReturn("456");  // Different customer ID

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 500.0, "Bearer validToken", null);

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Access denied: Customer ID mismatch.", response.getBody());
    }

    @Test
    void whenAccountFoundAndAuthorizationValid_thenUpdatesBalanceSuccessfully() {
        Long accountId = 1L;
        Account mockAccount = new Account();
        mockAccount.setCustomerId(123L);
        mockAccount.setBalance(1000.0);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(mockAccount));
        when(apiKeyValidator.isValidApiKey("valid-api-key")).thenReturn(true);

        ResponseEntity<String> response = accountServiceImpl.updateAccountBalance(accountId, 2000.0, "Bearer validToken", "valid-api-key");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Account balance updated successfully.", response.getBody());
        assertEquals(2000.0, mockAccount.getBalance());
    }

    @Test
    void decryptAccountData_DecryptionFails_ThrowsRuntimeException() {
        doThrow(new RuntimeException("Decryption error")).when(aes256Utils).aesDecrypt("encryptedAccountNumber");

        assertThatThrownBy(() -> accountServiceImpl.decryptAccountData(mockAccount))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error decrypting Account data for ID: 1");
    }

    @Test
    void decryptCreditCardAccountData_DecryptionFails_ThrowsRuntimeException() {
        doThrow(new RuntimeException("Decryption error")).when(aes256Utils).aesDecrypt("encryptedCreditCardNumber");

        assertThatThrownBy(() -> accountServiceImpl.decryptCreditCardAccountData(mockCreditCardAccount))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error decrypting Credit Card Account data for ID: null");
    }

   @Test
    void testGetCreditCardAccountDetailsByAccountId_Success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(mockCreditCardAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenReturn(ResponseEntity.ok(mockCustomerDTO));

        CreditCardAccountDTO result = accountServiceImpl.getCreditCardAccountDetailsByAccountId(1L);

        assertAll("Verify CreditCardAccountDTO fields",
                () -> assertEquals("Kasireddy Reddy", result.getAccountHolderName()),
                () -> assertEquals(mockCreditCardAccount.getTotalCreditLimit(), result.getTotalCreditLimit()),
                () -> assertEquals(mockCreditCardAccount.getAmountSpent(), result.getAmountSpent()),
                () -> assertEquals(mockCreditCardAccount.getAvailableCreditLimit(), result.getAvailableCreditLimit()),
                () -> assertEquals(mockCreditCardAccount.getMinimumAmountDue(), result.getMinimumAmountDue()),
                () -> assertEquals(mockCreditCardAccount.getPaymentDueDate(), result.getPaymentDueDate()),
                () -> assertEquals(mockCreditCardAccount.getRewardPoints(), result.getRewardPoints())
        );

        verify(accountRepository, times(1)).findById(1L);
        verify(creditCardAccountRepository, times(1)).findByAccountId(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void getAccountDetailsById_SavingsAccount() {
        mockAccount.setAccountType(new AccountType("Savings"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenReturn(ResponseEntity.ok(mockCustomerDTO));

        AccountDTO accountDTO = accountServiceImpl.getAccountDetailsById(1L);
        assertAll(
                () -> assertThat(accountDTO.getAccountType()).isEqualTo("Savings"),
                () -> assertThat(accountDTO.getInterestRate()).isEqualTo(10.00),
                () -> assertThat(accountDTO.getInterestAccrued()).isEqualTo(10.00)
        );
        verify(accountRepository, times(1)).findById(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void getAccountDetailsById_FixedDepositAccount() {
        mockAccount.setAccountType(new AccountType("Fixed Deposit"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenReturn(ResponseEntity.ok(mockCustomerDTO));

        AccountDTO accountDTO = accountServiceImpl.getAccountDetailsById(1L);
        assertAll(
                () -> assertThat(accountDTO.getAccountType()).isEqualTo("Fixed Deposit"),
                () -> assertThat(accountDTO.getInterestRate()).isEqualTo(10.00),
                () -> assertThat(accountDTO.getMaturityDate()).isEqualTo("26-02-2025"),
                () -> assertThat(accountDTO.getDepositTerm()).isEqualTo(10)
        );
        verify(accountRepository, times(1)).findById(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void getAccountDetailsById_CheckingsAccount() {
        mockAccount.setAccountType(new AccountType("Checkings Account"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(mockAccount));
        when(customerFeignClient.getCustomerById(12345L))
                .thenReturn(ResponseEntity.ok(mockCustomerDTO));

        AccountDTO accountDTO = accountServiceImpl.getAccountDetailsById(1L);
        assertAll(
                () -> assertThat(accountDTO.getAccountType()).isEqualTo("Checkings Account"),
                () -> assertThat(accountDTO.getInterestRate()).isNull(),
                () -> assertThat(accountDTO.getInterestAccrued()).isNull()
        );
        verify(accountRepository, times(1)).findById(1L);
        verify(customerFeignClient, times(1)).getCustomerById(12345L);
    }

    @Test
    void getAccountDetailsById_CreditCardAccountFound() {
        Long customerId = 1L;
        Long accountId = 1L;

        Account account = new Account();
        account.setId(accountId);
        account.setAccountNumber("123456");

        AccountType accountType = new AccountType();
        accountType.setTypeName("Credit Card");
        account.setAccountType(accountType);
        account.setBalance(5000.00);

        CreditCardAccount creditCardAccount = new CreditCardAccount();
        creditCardAccount.setAvailableCreditLimit(5000.00);

        when(accountRepository.findByCustomerId(customerId)).thenReturn(List.of(account));
        when(creditCardAccountRepository.findByAccountId(accountId)).thenReturn(Optional.of(creditCardAccount));

        List<AccountOverviewDTO> result = accountServiceImpl.getAccountDetailsByCustomerId(customerId);

        assertAll(
                () -> assertNotNull(result, "Result should not be null"),
                () -> assertEquals(1, result.size(), "Result should contain one account"),
                () -> assertEquals(5000.00, result.get(0).getBalance(), "Total credit limit should match"),
                () -> assertEquals("Credit Card", result.get(0).getAccountType(), "Account type should be CreditCard")
        );

        verify(accountRepository, times(1)).findByCustomerId(customerId);
        verify(creditCardAccountRepository, times(1)).findByAccountId(accountId);
    }

    @Test
    void shouldRetrieveAllAccountsForCustomer() {
        Long customerId = 12345L;

        Account savingsAccount = new Account();
        savingsAccount.setId(1L);
        savingsAccount.setAccountNumber("ACC123");
        savingsAccount.setBalance(5000.00);
        savingsAccount.setAccountType(new AccountType("Savings"));

        Account checkingAccount = new Account();
        checkingAccount.setId(2L);
        checkingAccount.setAccountNumber("ACC456");
        checkingAccount.setBalance(3000.00);
        checkingAccount.setAccountType(new AccountType("Checkings"));

        when(accountRepository.findByCustomerId(customerId)).thenReturn(List.of(savingsAccount, checkingAccount));

        List<AccountOverviewDTO> accounts = accountServiceImpl.getAccountDetailsByCustomerId(customerId);

        assertThat(accounts).hasSize(2);
        assertThat(accounts.get(0).getBalance()).isEqualTo(5000.00);
        assertThat(accounts.get(1).getBalance()).isEqualTo(3000.00);
        assertThat(accounts.get(0).getAvailableCreditLimit()).isNull();
        assertThat(accounts.get(1).getAvailableCreditLimit()).isNull();

        verify(accountRepository, times(1)).findByCustomerId(customerId);
    }

}
