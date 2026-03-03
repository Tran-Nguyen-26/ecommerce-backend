package com.ttn.ecommerce.modules.order.application.port;

import java.math.BigDecimal;

public interface CatalogPort {

  /**
   * Lấy thông tin variant để snapshot vào OrderItem.
   * Throw BusinessException(VARIANT_NOT_FOUND) nếu không tìm thấy.
   */
  VariantSnapshot getVariantBySku(String sku);

  // Field mà order cần 
  record VariantSnapshot(
    String sku,
    String productName,
    String variantName,
    String imageUrl,
    BigDecimal price
  ) {}
}