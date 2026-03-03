package com.ttn.ecommerce.shared.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpringEventPublisher implements EventPublisherPort {

  private final ApplicationEventPublisher publisher;

  @Override
  public void publish(DomainEvent event) {
    log.debug("[EVENT] Publishing: type={} id={} occurredAt={}",
      event.getEventType(),
      event.getEventId(),
      event.getOccurredAt());
    publisher.publishEvent(event);
  }
}