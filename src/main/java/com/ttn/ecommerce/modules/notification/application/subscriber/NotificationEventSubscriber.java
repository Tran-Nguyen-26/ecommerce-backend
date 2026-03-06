package com.ttn.ecommerce.modules.notification.application.subscriber;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.notification.application.event.NotificationEventHandler;
import com.ttn.ecommerce.shared.event.events.OrderStatusChangedEvent;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class NotificationEventSubscriber {

  private final NotificationEventHandler handler;

  @EventListener
  public void on(OrderStatusChangedEvent event) {
    handler.onOrderStatusChanged(event);
  }
}