package com.ttn.ecommerce.shared.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.infrastructure.config.RabbitMQConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RabbitMQEventPushlihserPort implements EventPublisherPort {

  private final RabbitTemplate rabbitTemplate;

  @Override
  public void publish(DomainEvent event) {
    String routingKey = "order.event." + event.getClass().getSimpleName();

    log.info("Pushing event {} to RabbitMQ with routing key: {}", event.getEventId(), routingKey);

    rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, routingKey, event);
  }
  
}
