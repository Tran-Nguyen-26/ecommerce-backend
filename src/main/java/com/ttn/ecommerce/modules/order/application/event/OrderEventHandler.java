package com.ttn.ecommerce.modules.order.application.event;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.application.OrderService;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventHandler {

  private final OrderService orderService;

  public void onPaymentCompleted(PaymentCompletedEvent event) {
    log.info("Confirm order: {}", event.getOrderId());
    orderService.confirmOrder(event.getOrderId());
  }

  public void onPaymentFailed(PaymentFailedEvent event) {
    log.info("Cancel order due to payment failure: {}", event.getOrderId());
    orderService.cancelOrderBySystem(event.getOrderId());
  }
}