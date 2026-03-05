package com.ttn.ecommerce.modules.inventory.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.inventory.domain.Stock;

public record StockResponse(
  UUID id,
  String sku,
  int quantity,
  int reservedQuantity,
  int available,
  LocalDateTime updatedAt
) {
  public static StockResponse from(Stock stock) {
    return new StockResponse(
      stock.getId(),
      stock.getSku(),
      stock.getQuantity(),
      stock.getReservedQuantity(),
      stock.getAvailable(),
      stock.getUpdatedAt()
    );
  }
}