package com.ttn.ecommerce.modules.order.application.event;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.order.domain.OrderStatusHistory;
import com.ttn.ecommerce.modules.order.infrastructure.OrderJpaRepository;
import com.ttn.ecommerce.modules.order.infrastructure.OrderStatusHistoryJpaRepository;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventHandler {

  private final OrderJpaRepository orderRepository;
  private final OrderStatusHistoryJpaRepository historyRepository;

  @EventListener
  public void onPaymentCompleted(PaymentCompletedEvent event) {
    log.info("Confirm order: {}", event.getOrderId());
    updateStatus(event.getOrderId(),
      Order.OrderStatus.CONFIRMED, "Thanh toán thành công", "SYSTEM");
  }

  @EventListener
  public void onPaymentFailed(PaymentFailedEvent event) {
    log.info("Cancel order due to payment failure: {}",
              event.getOrderId());
    updateStatus(event.getOrderId(),
      Order.OrderStatus.CANCELLED, "Thanh toán thất bại", "SYSTEM");
  }

  private void updateStatus(UUID orderId,
          Order.OrderStatus newStatus, String note, String by) {
    orderRepository.findById(orderId).ifPresent(order -> {
      Order.OrderStatus prev = order.getStatus();
      order.setStatus(newStatus);
      order.setUpdatedAt(LocalDateTime.now());

      OrderStatusHistory history = new OrderStatusHistory();
      history.setOrder(order);
      history.setFromStatus(prev);
      history.setToStatus(newStatus);
      history.setNote(note);
      history.setCreatedBy(by);

      order.getStatusHistories().add(history);
      orderRepository.save(order);
    });
  }
}