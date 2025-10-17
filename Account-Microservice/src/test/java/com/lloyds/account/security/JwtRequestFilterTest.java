package com.lloyds.account.security;

import com.lloyds.account.service.redis.RedisService;
import com.lloyds.account.util.APIKeyValidator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.io.PrintWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtRequestFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RedisService redisService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtRequestFilter jwtRequestFilter;

    @Mock
    private APIKeyValidator apiKeyValidator;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_ValidJwt() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String jti = "valid-jti";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractJti(token)).thenReturn(jti);
        when(redisService.isTokenBlacklisted(jti)).thenReturn(false);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractId(token)).thenReturn("12345");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).isTokenValid(token);
        verify(jwtUtil, times(1)).extractId(token);
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isInstanceOf(UsernamePasswordAuthenticationToken.class);
    }

    @Test
    void doFilterInternal_BlacklistedJwt() throws ServletException, IOException {
        String token = "blacklisted.jwt.token";
        String jti = "blacklisted-jti";
        PrintWriter writer = mock(PrintWriter.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractJti(token)).thenReturn(jti);
        when(redisService.isTokenBlacklisted(jti)).thenReturn(true);
        when(response.getWriter()).thenReturn(writer);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(response, times(1)).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(writer, times(1)).write("{\"error\": \"Token is blacklisted\"}"); // Ensure JSON response is written
        verify(filterChain, never()).doFilter(request, response);
    }


    @Test
    void doFilterInternal_InvalidJwt() throws ServletException, IOException {
        String token = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.isTokenValid(token)).thenReturn(false);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).isTokenValid(token);
        verify(jwtUtil, never()).extractId(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilterInternal_NoAuthorizationHeader() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, never()).isTokenValid(anyString());
        verify(jwtUtil, never()).extractId(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilterInternal_EmptyAuthorizationHeader() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, never()).isTokenValid(anyString());
        verify(jwtUtil, never()).extractId(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilterInternal_ValidTokenButNullCustomerId() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String jti = "valid-jti";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractJti(token)).thenReturn(jti);
        when(redisService.isTokenBlacklisted(jti)).thenReturn(false);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractId(token)).thenReturn(null);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).isTokenValid(token);
        verify(jwtUtil, times(1)).extractId(token);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_ActuatorEndpoint_ShouldNotFilter() throws ServletException {
        when(request.getRequestURI()).thenReturn("/actuator/health");

        boolean result = jwtRequestFilter.shouldNotFilter(request);

        assertThat(result).isTrue();
    }

    @Test
    void doFilterInternal_AlreadyAuthenticated() throws ServletException, IOException {
        SecurityContextHolder.getContext().setAuthentication(mock(UsernamePasswordAuthenticationToken.class));
        when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, never()).isTokenValid(anyString());
        verify(jwtUtil, never()).extractId(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_NullJti() throws ServletException, IOException {
        String token = "valid.jwt.token";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractJti(token)).thenReturn(null);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractId(token)).thenReturn("12345");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    }

    @Test
    void shouldHandleInvalidAuthorizationHeaderFormat() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("InvalidFormat");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, never()).isTokenValid(anyString());
        verify(jwtUtil, never()).extractId(anyString());
        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldSkipFilterWhenValidServiceApiKeyProvided() throws ServletException, IOException {
        String validServiceApiKey = "valid-api-key";

        lenient().when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getHeader("X-Service-API-Key")).thenReturn(validServiceApiKey);
        when(apiKeyValidator.isValidApiKey(validServiceApiKey)).thenReturn(true);

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verify(apiKeyValidator, times(1)).isValidApiKey(validServiceApiKey);
        verify(jwtUtil, never()).extractJti(anyString());
        verify(redisService, never()).isTokenBlacklisted(anyString());
    }

    @Test
    void shouldHandleNullJti() throws ServletException, IOException {
        String token = "valid.jwt.token";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.extractJti(token)).thenReturn(null);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractId(token)).thenReturn("12345");

        jwtRequestFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    }

}