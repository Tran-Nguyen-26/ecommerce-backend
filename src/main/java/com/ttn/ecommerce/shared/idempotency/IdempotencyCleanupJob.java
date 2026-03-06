package com.ttn.ecommerce.shared.idempotency;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyCleanupJob {

  private final IdempotencyRecordRepository repository;

  // Chạy lúc 3:00 sáng mỗi ngày
  @Scheduled(cron = "0 0 3 * * *")
  @Transactional
  public void cleanupExpiredRecords() {
    repository.deleteAllByExpiresAtBefore(LocalDateTime.now());
    log.info("Cleaned up expired idempotency records");
  }
}