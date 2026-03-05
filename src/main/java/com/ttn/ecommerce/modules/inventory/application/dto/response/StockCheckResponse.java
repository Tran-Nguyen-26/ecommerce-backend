package com.ttn.ecommerce.modules.inventory.application.dto.response;

public record StockCheckResponse(
  String sku,
  int available,
  boolean inStock
) {}