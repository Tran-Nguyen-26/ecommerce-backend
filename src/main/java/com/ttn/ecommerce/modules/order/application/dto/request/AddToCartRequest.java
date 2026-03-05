package com.ttn.ecommerce.modules.order.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddToCartRequest(
  @NotBlank String sku,
  @NotNull @Min(1) Integer quantity
) {}