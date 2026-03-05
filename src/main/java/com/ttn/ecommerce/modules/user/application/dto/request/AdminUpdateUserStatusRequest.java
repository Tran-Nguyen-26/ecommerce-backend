package com.ttn.ecommerce.modules.user.application.dto.request;

import com.ttn.ecommerce.modules.user.domain.User;

import jakarta.validation.constraints.NotNull;

public record AdminUpdateUserStatusRequest(
  @NotNull User.UserStatus status,
  String reason
) {}
