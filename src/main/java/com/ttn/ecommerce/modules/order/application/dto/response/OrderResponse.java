package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.order.domain.OrderStatusHistory;

public record OrderResponse(
  UUID id,
  String status,
  String shippingName,
  String shippingPhone,
  String shippingAddress,
  BigDecimal subtotal,
  BigDecimal shippingFee,
  BigDecimal discountAmount,
  BigDecimal totalAmount,
  String note,
  List<OrderItemResponse> items,
  List<StatusHistoryResponse> statusHistory,
  LocalDateTime createdAt
) {
  public record StatusHistoryResponse(
    String fromStatus, String toStatus,
    String note, String createdBy,
    LocalDateTime createdAt
  ) {
    public static StatusHistoryResponse from(OrderStatusHistory h) {
      return new StatusHistoryResponse(
        h.getFromStatus() != null ? h.getFromStatus().name() : null,
        h.getToStatus().name(),
        h.getNote(), h.getCreatedBy(), h.getCreatedAt());
    }
  }

  public static OrderResponse from(Order order) {
    return new OrderResponse(
      order.getId(),
      order.getStatus().name(),
      order.getShippingName(),
      order.getShippingPhone(),
      order.getShippingAddress(),
      order.getSubtotal(),
      order.getShippingFee(),
      order.getDiscountAmount(),
      order.getTotalAmount(),
      order.getNote(),
      order.getItems().stream()
          .map(OrderItemResponse::from).toList(),
      order.getStatusHistories().stream()
          .map(StatusHistoryResponse::from).toList(),
      order.getCreatedAt()
    );
  }
}