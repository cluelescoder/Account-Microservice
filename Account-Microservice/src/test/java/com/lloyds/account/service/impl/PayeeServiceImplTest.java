package com.lloyds.account.service.impl;

import com.lloyds.account.dto.response.CustomerDTO;
import com.lloyds.account.entity.Account;
import com.lloyds.account.entity.Payee;
import com.lloyds.account.feign.CustomerInterface;
import com.lloyds.account.repository.PayeeRepository;
import com.lloyds.account.util.AES256Utils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class PayeeServiceImplTest {

    @Mock
    private PayeeRepository payeeRepository;

    @Mock
    private CustomerInterface customerFeignClient;

    @Mock
    private AES256Utils aes256Utils;


    @InjectMocks
    private PayeeServiceImpl payeeServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetPayeesForCustomer_ValidCustomerId() {
        Long customerId = 123L;

        Account payeeAccount = new Account();
        payeeAccount.setAccountNumber("12345678");
        payeeAccount.setCustomerId(456L);
        payeeAccount.setId(1L);

        Payee payee = new Payee();
        payee.setPayeeAccount(payeeAccount);

        List<Payee> payees = Collections.singletonList(payee);

        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setFirstName("John");
        customerDTO.setLastName("Doe");

        when(payeeRepository.findByCustomerId(customerId)).thenReturn(payees);
        when(customerFeignClient.getCustomerById(456L)).thenReturn(new ResponseEntity<>(customerDTO, HttpStatus.OK));
        when(aes256Utils.aesDecrypt(anyString())).thenReturn("12345678");

        List<Map<String, String>> result = payeeServiceImpl.getPayeesForCustomer(customerId);

        assertAll(
                () -> assertThat(result).isNotNull(),
                () -> assertThat(result).hasSize(1),
                () -> assertThat(result.get(0)).containsEntry("accountNumber", "12345678"),
                () -> assertThat(result.get(0)).containsEntry("customerName", "John Doe"),
                () -> assertThat(result.get(0)).containsEntry("id", "1")
        );
    }

    @Test
    void testGetPayeesForCustomer_NoPayeesFound() {
        Long customerId = 123L;

        when(payeeRepository.findByCustomerId(customerId)).thenReturn(Collections.emptyList());

        List<Map<String, String>> result = payeeServiceImpl.getPayeesForCustomer(customerId);

        assertThat(result).isEmpty();
    }
}
