package com.ttn.ecommerce.modules.notification.application;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ttn.ecommerce.shared.event.events.OrderStatusChangedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

  private final SseEmitterManager emitterManager;

  public void sendOrderStatusChanged(OrderStatusChangedEvent event) {

    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("orderId",    event.getOrderId());
    payload.put("fromStatus", event.getFromStatus());
    payload.put("toStatus",   event.getToStatus());
    payload.put("note",       event.getNote());
    payload.put("occurredAt", event.getOccurredAt());

    payload.put("message", buildMessage(event.getToStatus()));

    emitterManager.sendToUser(
        event.getUserId(),
        "ORDER_STATUS_CHANGED",
        payload);

    log.info("Sent order notification to user: {} order: {}",
        event.getUserId(), event.getOrderId());
  }

  private String buildMessage(String status) {
    return switch (status) {
      case "CONFIRMED"  -> "Đơn hàng đã được xác nhận";
      case "SHIPPING"   -> "Đơn hàng đang được giao";
      case "DELIVERED"  -> "Đơn hàng đã giao thành công";
      case "CANCELLED"  -> "Đơn hàng đã bị hủy";
      case "RETURNED"   -> "Đơn hàng đã hoàn trả";
      default           -> "Trạng thái đơn hàng đã thay đổi";
    };
  }
}