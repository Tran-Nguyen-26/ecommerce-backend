package com.ttn.ecommerce.shared.event.events;

import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.event.DomainEvent;
import com.ttn.ecommerce.shared.event.EventItemInfo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent extends DomainEvent {
  private UUID orderId;
  private UUID userId;
  private List<EventItemInfo> items;
}