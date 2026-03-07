package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardRevenueResponse(
  BigDecimal total,
  List<RevenueByDayResponse> byDay,
  Map<String, BigDecimal> byMethod
) {}