package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.modules.order.domain.CartItem;

public record CartResponse(
  UUID id,
  List<CartItemResponse> items,
  BigDecimal total
) {
  public record CartItemResponse(
    UUID id, String sku,
    int quantity, LocalDateTime addedAt
  ) {
    public static CartItemResponse from(CartItem item) {
      return new CartItemResponse(
        item.getId(), item.getSku(),
        item.getQuantity(), item.getAddedAt());
    }
  }
}