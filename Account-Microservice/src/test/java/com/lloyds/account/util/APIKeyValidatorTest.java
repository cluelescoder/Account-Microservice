package com.lloyds.account.util;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = APIKeyValidator.class)
@TestPropertySource(properties = "service.api.key=testApiKey")
class APIKeyValidatorTest {

    @Autowired
    private APIKeyValidator apiKeyValidator;

    @Test
    void givenValidApiKey_whenIsValidApiKey_thenReturnsTrue() {
        boolean isValid = apiKeyValidator.isValidApiKey("testApiKey");
        assertThat(isValid).isTrue();
    }

    @Test
    void givenInvalidApiKey_whenIsValidApiKey_thenReturnsFalse() {
        boolean isValid = apiKeyValidator.isValidApiKey("invalidApiKey");
        assertThat(isValid).isFalse();
    }
}