package com.ttn.ecommerce.modules.user.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.user.domain.User;

public record UserDetailResponse(
  UUID id,
  String email,
  String fullName,
  String phone,
  String role,
  String status,
  LocalDateTime createdAt,
  LocalDateTime updatedAt
) {
  public static UserDetailResponse from(User user) {
    return new UserDetailResponse(
      user.getId(),
      user.getEmail(),
      user.getFullName(),
      user.getPhone(),
      user.getRole().name(),
      user.getStatus().name(),
      user.getCreatedAt(),
      user.getUpdatedAt()
    );
  }
}