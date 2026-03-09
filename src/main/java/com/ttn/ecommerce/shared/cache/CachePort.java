package com.ttn.ecommerce.shared.cache;

import java.time.Duration;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;

public interface CachePort {

  void put(String key, Object value, Duration ttl);

  <T> Optional<T> get(String key, TypeReference<T> type);

  void evict(String key);

  void evictByPattern(String pattern);
}