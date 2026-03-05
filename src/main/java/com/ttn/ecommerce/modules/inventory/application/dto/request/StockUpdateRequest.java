package com.ttn.ecommerce.modules.inventory.application.dto.request;

import com.ttn.ecommerce.modules.inventory.domain.StockTransaction;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockUpdateRequest(
  @NotNull
  StockTransaction.TransactionType type,

  @NotNull @Min(1)
  Integer delta,

  String note
) {}