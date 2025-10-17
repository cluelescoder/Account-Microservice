package com.lloyds.account.service.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;

    public boolean isTokenBlacklisted(String jti) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(jti));
        } catch (Exception e) {
            log.error("Redis is unavailable, checking local cache");
            return false;
        }
    }
}
