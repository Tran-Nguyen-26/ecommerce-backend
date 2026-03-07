package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;

public record RevenueByDayResponse(
  String date,        // "2026-03-06"
  BigDecimal revenue
) {}