package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

import com.ttn.ecommerce.modules.order.domain.OrderItem;

public record OrderItemResponse(
  UUID id,
  String sku,
  String productName,
  String variantName,
  String imageUrl,
  BigDecimal unitPrice,
  int quantity,
  BigDecimal totalPrice
) {
  public static OrderItemResponse from(OrderItem item) {
    return new OrderItemResponse(
      item.getId(), item.getSku(),
      item.getProductName(), item.getVariantName(),
      item.getImageUrl(), item.getUnitPrice(),
      item.getQuantity(), item.getTotalPrice()
    );
  }
}