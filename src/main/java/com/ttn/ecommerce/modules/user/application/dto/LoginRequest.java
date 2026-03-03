package com.ttn.ecommerce.modules.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
  @NotBlank @Email String email,
  @NotBlank String password
) {}