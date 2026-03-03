package com.ttn.ecommerce.shared.event;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;

@Getter
public abstract class DomainEvent {

  private final UUID            eventId    = UUID.randomUUID();
  private final LocalDateTime   occurredAt = LocalDateTime.now();
  private final String          eventType  = this.getClass().getSimpleName();
  private final String          version    = "1.0"; // versioning cho sau này
}