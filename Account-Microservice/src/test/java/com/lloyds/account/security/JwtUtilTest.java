package com.lloyds.account.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    @InjectMocks
    private JwtUtil jwtUtil;

    private static final String SECRET_KEY = "mysecretkeymysecretkeymysecretkeymysecretkey";
    private static final int CUSTOMER_ID = 123456;
    private static final String JTI = "test-jti";

    private String validTokenWithJti;
    private String validTokenWithoutJti;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET_KEY);
        validTokenWithJti = generateValidToken(CUSTOMER_ID, JTI);
        validTokenWithoutJti = generateValidToken(CUSTOMER_ID, null);
    }

    private String generateValidToken(int customerId, String jti) {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY));
        return Jwts.builder()
                .setSubject(String.valueOf(customerId))
                .setId(jti) // Set JTI if provided
                .signWith(key)
                .compact();
    }

    @Test
    void testExtractId() {
        String extractedId = jwtUtil.extractId(validTokenWithJti);
        assertThat(extractedId).isEqualTo(String.valueOf(CUSTOMER_ID));
    }

    @Test
    void testInvalidToken() {
        String invalidToken = validTokenWithJti + "invalid";
        assertThrows(Exception.class, () -> jwtUtil.extractAllClaims(invalidToken));
    }

    @Test
    void testIsTokenValid() {
        assertThat(jwtUtil.isTokenValid(validTokenWithJti)).isTrue();
    }

    @Test
    void testIsTokenInvalid() {
        String invalidToken = validTokenWithJti + "invalid";
        assertThat(jwtUtil.isTokenValid(invalidToken)).isFalse();
    }

    @Test
    void testExtractJti_ValidTokenWithJti() {
        String extractedJti = jwtUtil.extractJti(validTokenWithJti);
        assertThat(extractedJti).isEqualTo(JTI);
    }

    @Test
    void testExtractJti_ValidTokenWithoutJti() {
        String extractedJti = jwtUtil.extractJti(validTokenWithoutJti);
        assertThat(extractedJti).isNull();
    }

    @Test
    void testExtractJti_InvalidToken() {
        String invalidToken = validTokenWithJti + "invalid";
        assertThrows(Exception.class, () -> jwtUtil.extractJti(invalidToken));
    }
}
