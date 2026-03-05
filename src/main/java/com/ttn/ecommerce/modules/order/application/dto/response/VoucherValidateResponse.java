package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;

public record VoucherValidateResponse(
  boolean valid,
  BigDecimal discount,
  String message
) {}