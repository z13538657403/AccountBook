package com.example.acountbook.service.cache;

import com.example.acountbook.dto.response.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class UserCacheService {

    private static final String USER_CACHE_PREFIX = "user:cache:";
    private static final long TTL_HOURS = 1;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public UserCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
    }

    public Optional<UserResponse> get(Long userId) {
        String json = redisTemplate.opsForValue().get(USER_CACHE_PREFIX + userId);
        if (json == null) return Optional.empty();
        try {
            return Optional.of(objectMapper.readValue(json, UserResponse.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void put(Long userId, UserResponse user) {
        try {
            String json = objectMapper.writeValueAsString(user);
            redisTemplate.opsForValue().set(
                    USER_CACHE_PREFIX + userId, json, TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception ignored) {
        }
    }

    public void evict(Long userId) {
        redisTemplate.delete(USER_CACHE_PREFIX + userId);
    }
}
