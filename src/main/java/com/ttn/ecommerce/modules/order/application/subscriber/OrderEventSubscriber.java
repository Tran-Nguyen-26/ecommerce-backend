package com.ttn.ecommerce.modules.order.application.subscriber;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.application.event.OrderEventHandler;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrderEventSubscriber {

  private final OrderEventHandler handler;

  @EventListener
  public void on(PaymentCompletedEvent event) {
    handler.onPaymentCompleted(event);
  }

  @EventListener
  public void on(PaymentFailedEvent event) {
    handler.onPaymentFailed(event);
  }
}