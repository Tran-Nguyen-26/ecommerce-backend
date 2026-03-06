package com.ttn.ecommerce.shared.idempotency;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyService {

  private final IdempotencyRecordRepository repository;
  private final ObjectMapper objectMapper;

  @Value("${app.idempotency.ttl-hours:24}")
  private int ttlHours;

  // check key tồn tại 
  public Optional<IdempotencyRecord> findExisting(String key, String path) {
    return repository
      .findByIdempotencyKeyAndRequestPath(key, path)
      .filter(r -> r.getExpiresAt().isAfter(LocalDateTime.now())); // chưa hết hạn
  }

  // Lưu result sau khi xử lý
  public void save(String key, String path, Object responseBody, int httpStatus) {
    try {
      IdempotencyRecord record = new IdempotencyRecord();
      record.setIdempotencyKey(key);
      record.setRequestPath(path);
      record.setResponseBody(objectMapper.writeValueAsString(responseBody));
      record.setHttpStatus(httpStatus);
      record.setExpiresAt(LocalDateTime.now().plusHours(ttlHours));

      repository.save(record);
      log.debug("Saved idempotency record: key={} path={}", key, path);

    } catch (Exception e) {
      // Không throw — lưu fail không block response
      log.warn("Failed to save idempotency record: {}", e.getMessage());
    }
  }

  // Parse response body từ cache
  public <T> T parseResponse(IdempotencyRecord record, Class<T> type) {
    try {
      return objectMapper.readValue(record.getResponseBody(), type);
    } catch (Exception e) {
      throw new RuntimeException("Failed to parse cached response", e);
    }
  }
}