package com.ttn.ecommerce.modules.user.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
  @NotBlank String fullName,
  String phone
) {}