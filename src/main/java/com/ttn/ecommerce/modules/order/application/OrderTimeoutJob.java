package com.ttn.ecommerce.modules.order.application;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.order.domain.OrderStatusHistory;
import com.ttn.ecommerce.modules.order.infrastructure.OrderJpaRepository;
import com.ttn.ecommerce.shared.event.EventItemInfo;
import com.ttn.ecommerce.shared.event.EventPublisherPort;
import com.ttn.ecommerce.shared.event.events.OrderCancelledEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// modules/order/application/OrderTimeoutJob.java
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderTimeoutJob {

  private final OrderJpaRepository orderRepository;
  private final EventPublisherPort eventPublisher;

  @Value("${app.order.payment-timeout-minutes:15}")
  private int paymentTimeoutMinutes;

  // Chạy mỗi 5 phút
  @Scheduled(fixedDelayString = "${app.order.timeout-check-interval-ms:300000}")
  @Transactional
  public void cancelExpiredOrders() {
    LocalDateTime expiredBefore = LocalDateTime.now()
        .minusMinutes(paymentTimeoutMinutes);

    List<Order> expiredOrders = orderRepository
      .findAllByStatusAndCreatedAtBefore(
        Order.OrderStatus.PENDING_PAYMENT,
        expiredBefore);

    if (expiredOrders.isEmpty()) {
      log.debug("No expired orders found");
      return;
    }

    log.info("Found {} expired orders to cancel", expiredOrders.size());

    expiredOrders.forEach(this::cancelExpiredOrder);
  }

  private void cancelExpiredOrder(Order order) {
    try {
      order.setStatus(Order.OrderStatus.CANCELLED);
      order.setUpdatedAt(LocalDateTime.now());

      OrderStatusHistory history = new OrderStatusHistory();
      history.setOrder(order);
      history.setFromStatus(Order.OrderStatus.PENDING_PAYMENT);
      history.setToStatus(Order.OrderStatus.CANCELLED);
      history.setNote(String.format(
        "Tự động hủy sau %d phút chưa thanh toán",
        paymentTimeoutMinutes));
      history.setCreatedBy("SYSTEM");
      order.getStatusHistories().add(history);

      orderRepository.save(order);

      // Publish event → Inventory tự release stock
      List<EventItemInfo> items = order.getItems().stream()
        .map(i -> new EventItemInfo(
          i.getSku(), i.getQuantity()))
        .toList();

      eventPublisher.publish(new OrderCancelledEvent(
          order.getId(), items, false));

      log.info("✅ Auto cancelled order: {} (created: {})",
        order.getId(), order.getCreatedAt());

    } catch (Exception e) {
      // Không throw — 1 order lỗi không ảnh hưởng order khác
      log.error("Failed to cancel order: {}", order.getId(), e);
    }
  }
}