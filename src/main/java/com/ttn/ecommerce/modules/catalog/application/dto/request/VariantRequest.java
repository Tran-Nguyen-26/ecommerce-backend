package com.ttn.ecommerce.modules.catalog.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VariantRequest(
  @NotBlank String sku,
  String name,
  String attributes,
  @NotNull @DecimalMin("0.0") BigDecimal price,
  BigDecimal originalPrice,
  String imageUrl
) {}