package com.ttn.ecommerce.modules.order.application.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
  @NotNull UUID addressId,
  String note,
  String voucherCode
) {}