package com.ttn.ecommerce.shared.event.events;

import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.event.DomainEvent;
import com.ttn.ecommerce.shared.event.EventItemInfo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PaymentCompletedEvent extends DomainEvent {
  private final UUID orderId;
  private final UUID paymentId;
  private final List<EventItemInfo> items;
}
