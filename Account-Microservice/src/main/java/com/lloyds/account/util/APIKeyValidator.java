package com.lloyds.account.util;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
public class APIKeyValidator {

    @Value("${service.api.key}")
    private String validApiKey;

    public boolean isValidApiKey(String apiKey) {
        return validApiKey.equals(apiKey);
    }
}