package com.ttn.ecommerce.modules.user.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "refresh_tokens",
  indexes = {
    @Index(name = "idx_refresh_tokens_user_id",
            columnList = "user_id"),
    @Index(name = "idx_refresh_tokens_token",
            columnList = "token",
            unique = true)
  }
)
@Getter 
@Setter
@NoArgsConstructor
public class RefreshToken extends BaseEntity {

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(nullable = false, unique = true)
  private String token;

  @Column(name = "expires_at", nullable = false)
  private LocalDateTime expiresAt;

  @Column(nullable = false)
  private boolean revoked = false;
}