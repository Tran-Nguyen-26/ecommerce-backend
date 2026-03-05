package com.ttn.ecommerce.modules.catalog.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;

public record VariantResponse(
  UUID id,
  String sku,
  String name,
  String attributes,
  BigDecimal price,
  BigDecimal originalPrice,
  String imageUrl,
  String status
) {
  public static VariantResponse from(ProductVariant v) {
    return new VariantResponse(
      v.getId(), v.getSku(), v.getName(),
      v.getAttributes(), v.getPrice(), v.getOriginalPrice(),
      v.getImageUrl(), v.getStatus().name()
    );
  }
}