package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;

public record TopProductResponse(
  String     productName,
  String     sku,
  long       totalSold,
  BigDecimal totalRevenue
) {}