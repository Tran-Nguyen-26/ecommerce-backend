package com.ttn.ecommerce.shared.idempotency;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "idempotency_records")
@Getter @Setter
@NoArgsConstructor
public class IdempotencyRecord extends BaseEntity {

  @Column(name = "idempotency_key", nullable = false, unique = true)
  private String idempotencyKey;

  // Lưu tên endpoint để tránh dùng chung key giữa các API
  @Column(name = "request_path", nullable = false)
  private String requestPath;

  // Lưu response để trả về lại
  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "response_body", columnDefinition = "jsonb", nullable = false)
  private String responseBody;

  // HTTP status code
  @Column(name = "http_status", nullable = false)
  private int httpStatus;

  // Tự động xóa sau 24h
  @Column(name = "expires_at", nullable = false)
  private LocalDateTime expiresAt;
}