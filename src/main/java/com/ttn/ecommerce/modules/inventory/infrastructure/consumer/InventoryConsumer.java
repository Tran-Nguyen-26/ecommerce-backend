package com.ttn.ecommerce.modules.inventory.infrastructure.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.infrastructure.config.RabbitMQConfig;
import com.ttn.ecommerce.modules.inventory.application.event.InventoryEventHandler;
import com.ttn.ecommerce.shared.event.events.OrderCancelledEvent;
import com.ttn.ecommerce.shared.event.events.OrderCreatedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentCompletedEvent;
import com.ttn.ecommerce.shared.event.events.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
@RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
public class InventoryConsumer {
  
  private final InventoryEventHandler handler;

  @RabbitHandler
  public void handle(OrderCreatedEvent event) {
    log.info("[MQ-RECEIVE] OrderCreatedEvent: {}", event.getOrderId());
    handler.onOrderCreated(event);
  }

  @RabbitHandler
  public void handle(PaymentCompletedEvent event) {
    log.info("[MQ-RECEIVE] PaymentCompletedEvent: {}", event.getOrderId());
    handler.onPaymentCompleted(event);
  }

  @RabbitHandler
  public void handle(PaymentFailedEvent event) {
    log.info("[MQ-RECEIVE] PaymentFailedEvent: {}", event.getOrderId());
    handler.onPaymentFailed(event);
  }

  @RabbitHandler
  public void handle(OrderCancelledEvent event) {
    log.info("[MQ-RECEIVE] OrderCancelledEvent: {}", event.getOrderId());
    handler.onOrderCancelled(event);
  }
}
