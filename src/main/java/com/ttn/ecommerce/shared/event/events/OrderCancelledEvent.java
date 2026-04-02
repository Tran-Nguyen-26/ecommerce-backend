package com.ttn.ecommerce.shared.event.events;

import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.event.DomainEvent;
import com.ttn.ecommerce.shared.event.EventItemInfo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderCancelledEvent extends DomainEvent {
  private UUID orderId;
  private List<EventItemInfo> items;
  private boolean wasConfirmed; // true = cần restore, false = chỉ release
}