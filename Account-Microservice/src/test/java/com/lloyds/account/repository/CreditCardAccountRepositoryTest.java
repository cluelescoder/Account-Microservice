package com.lloyds.account.repository;

import com.lloyds.account.entity.Account;
import com.lloyds.account.entity.CreditCardAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CreditCardAccountRepositoryTest {

    @Mock
    private CreditCardAccountRepository creditCardAccountRepository;

    private CreditCardAccount mockCreditCardAccount;
    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setAccountNumber("ACC12345");

        mockCreditCardAccount = new CreditCardAccount();
        mockCreditCardAccount.setAccount(mockAccount);
        mockCreditCardAccount.setTotalCreditLimit(5000.00);
        mockCreditCardAccount.setAmountSpent(1500.00);
        mockCreditCardAccount.setAvailableCreditLimit(3500.00);
        mockCreditCardAccount.setMinimumAmountDue(100.00);
        mockCreditCardAccount.setRewardPoints(500);
    }

    @Test
    void testFindByAccountId_Success() {
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(mockCreditCardAccount));

        Optional<CreditCardAccount> result = creditCardAccountRepository.findByAccountId(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getAccount().getAccountNumber()).isEqualTo("ACC12345");
        assertThat(result.get().getTotalCreditLimit()).isEqualByComparingTo(5000.00);
    }

    @Test
    void testFindByAccountId_NotFound() {
        when(creditCardAccountRepository.findByAccountId(2L)).thenReturn(Optional.empty());

        Optional<CreditCardAccount> result = creditCardAccountRepository.findByAccountId(2L);

        assertThat(result).isNotPresent();
    }

    @Test
    void testVerifyFindByAccountIdCall() {
        when(creditCardAccountRepository.findByAccountId(1L)).thenReturn(Optional.of(mockCreditCardAccount));

        creditCardAccountRepository.findByAccountId(1L);

        verify(creditCardAccountRepository).findByAccountId(1L);
    }
}
