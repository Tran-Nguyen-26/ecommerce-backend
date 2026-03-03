package com.ttn.ecommerce.modules.payment.application.port;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.event.EventItemInfo;

public interface OrderPort {

  // Lấy thông tin order để tạo payment.
  OrderSnapshot getOrder(UUID orderId);

  record OrderSnapshot(
    UUID orderId,
    UUID userId,
    BigDecimal totalAmount,
    String status,
    List<EventItemInfo> items
  ) {}

  record ItemInfo(String sku, int quantity) {}
}