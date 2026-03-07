package com.ttn.ecommerce.modules.review.application.port;

import java.util.List;
import java.util.UUID;

public interface OrderPort {

  OrderSnapshot getOrder(UUID orderId, UUID userId);

  record OrderSnapshot(
    UUID orderId,
    UUID userId,
    String status,       
    List<ItemInfo> items     
  ) {}

  record ItemInfo(
    String sku,
    UUID productId
  ) {}
}