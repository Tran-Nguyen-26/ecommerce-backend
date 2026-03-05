package com.ttn.ecommerce.modules.order.application.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(
  @NotNull UUID addressId,
  String note,
  String voucherCode
) {}