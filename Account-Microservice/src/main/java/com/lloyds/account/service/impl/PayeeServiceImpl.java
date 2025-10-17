package com.lloyds.account.service.impl;
import com.lloyds.account.dto.response.CustomerDTO;
import com.lloyds.account.entity.Payee;
import com.lloyds.account.feign.CustomerInterface;
import com.lloyds.account.repository.PayeeRepository;
import com.lloyds.account.service.AccountService;
import com.lloyds.account.service.PayeeService;
import com.lloyds.account.util.AES256Utils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PayeeServiceImpl implements PayeeService {

    private final PayeeRepository payeeRepository;
    private final CustomerInterface customerFeignClient;
    private final AES256Utils aes256Utils;


    // Constructor Injection
    public PayeeServiceImpl(PayeeRepository payeeRepository, CustomerInterface customerFeignClient, AES256Utils aes256Utils) {
        this.payeeRepository = payeeRepository;
        this.customerFeignClient = customerFeignClient;
        this.aes256Utils = aes256Utils;
    }

    /**
     * Retrieve Payee details for a specific customer.
     *
     * @param customerId CustomerDTO ID
     * @return List of Payee details
     */
    public List<Map<String, String>> getPayeesForCustomer(Long customerId) {
        List<Payee> payees = payeeRepository.findByCustomerId(customerId);

        return payees.stream().map(payee -> {
            ResponseEntity<CustomerDTO> response = customerFeignClient.getCustomerById(payee.getPayeeAccount().getCustomerId());
            return Map.of(
                    "accountNumber", aes256Utils.aesDecrypt(payee.getPayeeAccount().getAccountNumber()),
                    "customerName", Objects.requireNonNull(response.getBody()).getFirstName() + " " + response.getBody().getLastName(),
                    "id", String.valueOf(payee.getPayeeAccount().getId())            );
        }).collect(Collectors.toList());
    }
}
