package com.lloyds.account.service;

import java.util.List;
import java.util.Map;

public interface PayeeService {
    List<Map<String, String>> getPayeesForCustomer(Long customerId);
}
