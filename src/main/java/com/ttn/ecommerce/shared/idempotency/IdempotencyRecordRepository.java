package com.ttn.ecommerce.shared.idempotency;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {

    Optional<IdempotencyRecord> findByIdempotencyKeyAndRequestPath(String key, String path);

    // Xóa record hết hạn — dùng cho cleanup job
    void deleteAllByExpiresAtBefore(LocalDateTime now);
}