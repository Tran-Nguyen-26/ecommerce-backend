package com.ttn.ecommerce.shared.event;

import java.util.List;

public interface EventPublisherPort {

  /**
   * Publish 1 event
   */
  void publish(DomainEvent event);

  /**
   * Publish nhiều events cùng lúc
   */
  default void publishAll(List<DomainEvent> events) {
    events.forEach(this::publish);
  }
}