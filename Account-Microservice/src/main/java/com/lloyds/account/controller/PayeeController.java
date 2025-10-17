package com.lloyds.account.controller;

import com.lloyds.account.security.JwtUtil;
import com.lloyds.account.service.PayeeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/payees")
public class PayeeController {


    private final PayeeService payeeService;
    private final JwtUtil jwtUtil;

    public PayeeController(PayeeService payeeService, JwtUtil jwtUtil) {
        this.payeeService = payeeService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Endpoint to retrieve payee details for a customer.
     * @return List of Payee Details
     */
    @GetMapping()
    public ResponseEntity<List<Map<String, String>>> getPayeeDetailsForCustomer( @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {

        String token = authorizationHeader.replace("Bearer ", "");
        String customerIdFromToken = jwtUtil.extractId(token);
        Long customerIdFromTokenAsLong = Long.parseLong(customerIdFromToken);

        List<Map<String, String>> payeeDetails = payeeService.getPayeesForCustomer(customerIdFromTokenAsLong);
        return ResponseEntity.ok(payeeDetails);
    }


}