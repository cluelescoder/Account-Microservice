package com.lloyds.account.feign;

import com.lloyds.account.dto.response.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@PropertySource("classpath:config.properties")
@FeignClient(name = "customer-service", url = "${lloyds.customer.service.url}")
public interface CustomerInterface {

    @GetMapping("customers/{id}")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) ;
}

