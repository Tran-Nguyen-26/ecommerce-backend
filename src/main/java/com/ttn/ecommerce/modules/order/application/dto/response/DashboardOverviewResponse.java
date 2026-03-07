package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;

public record DashboardOverviewResponse(
  // Doanh thu
  BigDecimal revenueToday,
  BigDecimal revenueThisWeek,
  BigDecimal revenueThisMonth,

  // Đơn hàng hôm nay
  long ordersToday,
  long ordersPendingPayment,
  long ordersConfirmed,
  long ordersShipping,

  // Khách hàng
  long newCustomersToday,
  long newCustomersThisMonth,
  long totalCustomers
) {}