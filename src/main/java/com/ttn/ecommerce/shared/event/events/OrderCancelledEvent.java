package com.ttn.ecommerce.shared.event.events;

import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.event.DomainEvent;
import com.ttn.ecommerce.shared.event.EventItemInfo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class OrderCancelledEvent extends DomainEvent {
  private final UUID orderId;
  private final List<EventItemInfo> items;
  private final boolean wasConfirmed; // true = cần restore, false = chỉ release
}