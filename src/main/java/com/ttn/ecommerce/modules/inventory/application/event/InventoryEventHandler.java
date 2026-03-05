package com.ttn.ecommerce.modules.inventory.application.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.inventory.application.InventoryService;
import com.ttn.ecommerce.shared.event.events.OrderCancelledEvent;
import com.ttn.ecommerce.shared.event.events.OrderCreatedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventHandler {

  private final InventoryService inventoryService;

  // Order tạo thành công → reserve stock
  @EventListener
  public void onOrderCreated(OrderCreatedEvent event) {
    log.info("Reserve stock for order: {}", event.getOrderId());
    event.getItems().forEach(item ->
      inventoryService.reserveStock(
        item.getSku(), item.getQuantity(), event.getOrderId()));
  }

  // Thanh toán thành công → commit stock (trừ hàng thật)
  @EventListener
  public void onPaymentCompleted(PaymentCompletedEvent event) {
    log.info("Commit stock for order: {}", event.getOrderId());
    event.getItems().forEach(item ->
      inventoryService.commitStock(
        item.getSku(), item.getQuantity(), event.getOrderId()));
  }

  // Thanh toán thất bại → release reserved stock
  @EventListener
  public void onPaymentFailed(PaymentFailedEvent event) {
    log.info("Release stock for order: {}", event.getOrderId());
    event.getItems().forEach(item ->
      inventoryService.releaseStock(
        item.getSku(), item.getQuantity(), event.getOrderId()));
  }

  // Đơn bị hủy
  @EventListener
  public void onOrderCancelled(OrderCancelledEvent event) {
    log.info("Handle cancel for order: {}", event.getOrderId());
    event.getItems().forEach(item -> {
      if (event.isWasConfirmed()) {
        // Đã commit → restore lại quantity
        inventoryService.restoreStock(
          item.getSku(), item.getQuantity(), event.getOrderId());
      } else {
        // Chỉ reserved → release
        inventoryService.releaseStock(
          item.getSku(), item.getQuantity(), event.getOrderId());
      }
    });
  }
}