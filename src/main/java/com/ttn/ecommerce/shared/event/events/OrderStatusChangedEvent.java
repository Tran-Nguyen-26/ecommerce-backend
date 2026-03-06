package com.ttn.ecommerce.shared.event.events;

import java.util.UUID;

import com.ttn.ecommerce.shared.event.DomainEvent;

import lombok.Getter;

@Getter
public class OrderStatusChangedEvent extends DomainEvent {

  private final UUID   orderId;
  private final UUID   userId;
  private final String fromStatus;
  private final String toStatus;
  private final String note;

  public OrderStatusChangedEvent(UUID orderId, UUID userId,
          String fromStatus, String toStatus, String note) {
    this.orderId    = orderId;
    this.userId     = userId;
    this.fromStatus = fromStatus;
    this.toStatus   = toStatus;
    this.note       = note;
  }
}