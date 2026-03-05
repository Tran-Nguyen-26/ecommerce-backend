package com.ttn.ecommerce.modules.inventory.application.subscriber;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.inventory.application.event.InventoryEventHandler;
import com.ttn.ecommerce.shared.event.events.OrderCancelledEvent;
import com.ttn.ecommerce.shared.event.events.OrderCreatedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryEventSubscriber {

  private final InventoryEventHandler handler;

  @EventListener
  public void on(OrderCreatedEvent event) {
    handler.onOrderCreated(event);
  }

  @EventListener
  public void on(PaymentCompletedEvent event) {
    handler.onPaymentCompleted(event);
  }

  @EventListener
  public void on(PaymentFailedEvent event) {
    handler.onPaymentFailed(event);
  }

  @EventListener
  public void on(OrderCancelledEvent event) {
    handler.onOrderCancelled(event);
  }
}