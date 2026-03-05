package com.ttn.ecommerce.modules.user.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.user.domain.User;

public record UserResponse(
  UUID id,
  String email,
  String fullName,
  String phone,
  String role,
  LocalDateTime createdAt
) {
  public static UserResponse from(User user) {
    return new UserResponse(
      user.getId(), user.getEmail(), user.getFullName(),
      user.getPhone(), user.getRole().name(), user.getCreatedAt()
    );
  }
}