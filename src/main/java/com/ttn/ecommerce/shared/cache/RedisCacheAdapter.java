package com.ttn.ecommerce.shared.cache;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisCacheAdapter implements CachePort {

  private final RedisTemplate<String, Object> redisTemplate;
  private final ObjectMapper objectMapper;

  @Override
  public void put(String key, Object value, Duration ttl) {
    try {
      redisTemplate.opsForValue().set(key, value, ttl);
      log.debug("Cache PUT: {}", key);
    } catch (Exception e) {
      // Cache fail → không crash app
      log.warn("Cache PUT failed: {} — {}",
        key, e.getMessage());
    }
  }

  @Override
  public <T> Optional<T> get(String key, TypeReference<T> type) {
    try {
      Object value = redisTemplate.opsForValue().get(key);
      if (value == null) {
        log.debug("Cache MISS: {}", key);
        return Optional.empty();
      }
      // Convert sang đúng type qua ObjectMapper
      T result = objectMapper.convertValue(value, type);
      log.debug("Cache HIT: {}", key);
      return Optional.of(result);
    } catch (Exception e) {
      log.warn("Cache GET failed: {} — {}",
        key, e.getMessage());
      return Optional.empty();
    }
  }

  @Override
  public void evict(String key) {
    try {
      redisTemplate.delete(key);
      log.debug("Cache EVICT: {}", key);
    } catch (Exception e) {
      log.warn("Cache EVICT failed: {} — {}",
        key, e.getMessage());
    }
  }

  @Override
  public void evictByPattern(String pattern) {
    try {
      Set<String> keys = redisTemplate.keys(pattern);
      if (keys != null && !keys.isEmpty()) {
        redisTemplate.delete(keys);
        log.debug("Cache EVICT pattern: {} ({} keys)",
          pattern, keys.size());
      }
    } catch (Exception e) {
      log.warn("Cache EVICT pattern failed: {} — {}",
        pattern, e.getMessage());
    }
  }
}