package com.lloyds.account.security;

import com.lloyds.account.service.redis.RedisService;
import com.lloyds.account.util.APIKeyValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Slf4j
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RedisService redisService;
    private final APIKeyValidator apiKeyValidator;

    public JwtRequestFilter(JwtUtil jwtUtil, RedisService redisService, APIKeyValidator apiKeyValidator) {
        this.jwtUtil = jwtUtil;
        this.redisService = redisService;
        this.apiKeyValidator = apiKeyValidator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");
        String jwt = null;
        final String serviceApiKey = request.getHeader("X-Service-API-Key");

        if(serviceApiKey != null && apiKeyValidator.isValidApiKey(serviceApiKey)){
            log.info("Skipping the Request Filtering for Api-Service");
            chain.doFilter(request, response);
            return;
        }

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            log.info("JWT extracted from header.");
        } else {
            log.warn("Authorization header is missing or does not start with 'Bearer '.");
        }

        String jti = jwtUtil.extractJti(jwt);

        if (redisService.isTokenBlacklisted(jti)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Token is blacklisted\"}");
            return;
        }

        if (jwt != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.isTokenValid(jwt)) {
                log.info("JWT is valid.");
                String customerId = jwtUtil.extractId(jwt);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        customerId, null, null
                );

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                log.warn("JWT is invalid or expired.");
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.startsWith("/actuator");
    }

}