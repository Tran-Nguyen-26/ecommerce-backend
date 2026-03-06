package com.ttn.ecommerce.modules.notification.application.event;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.notification.application.NotificationService;
import com.ttn.ecommerce.shared.event.events.OrderStatusChangedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventHandler {

  private final NotificationService notificationService;

  public void onOrderStatusChanged(OrderStatusChangedEvent event) {
    notificationService.sendOrderStatusChanged(event);
  }
}