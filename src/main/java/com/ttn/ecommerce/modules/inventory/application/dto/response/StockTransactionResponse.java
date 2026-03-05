package com.ttn.ecommerce.modules.inventory.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.inventory.domain.StockTransaction;

public record StockTransactionResponse(
  UUID id,
  String sku,
  int delta,
  String type,
  UUID referenceId,
  String note,
  LocalDateTime createdAt
) {
  public static StockTransactionResponse from(StockTransaction tx) {
    return new StockTransactionResponse(
      tx.getId(), tx.getSku(), tx.getDelta(),
      tx.getType().name(), tx.getReferenceId(),
      tx.getNote(), tx.getCreatedAt()
    );
  }
}