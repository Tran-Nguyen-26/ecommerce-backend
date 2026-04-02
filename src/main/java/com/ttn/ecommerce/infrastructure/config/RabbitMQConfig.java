package com.ttn.ecommerce.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class RabbitMQConfig {
  
  public static final String ORDER_EXCHANGE = "order.topic.exchange";
  // private static final String ORDER_CREATED_QUEUE = "order.created.queue";
  // private static final String ORDER_CREATED_ROUTING_KEY = "order.created";

  public static final String INVENTORY_QUEUE = "inventory.order.queue";
  public static final String NOTIFICATION_QUEUE = "notification.order.queue";

  public static final String ORDER_EVENT_PATTERN = "order.event.#"; 
  public static final String ORDER_STOCK_PATTERN = "order.event.*";

  @Bean
  public TopicExchange orderExchange() {
    return new TopicExchange(ORDER_EXCHANGE);
  }

  @Bean
  public Queue inventoryQueue() {
    return new Queue(INVENTORY_QUEUE, true);
  }

  @Bean
  public Queue notificationQueue() {
    return new Queue(NOTIFICATION_QUEUE, true);
  }

  @Bean
  public Binding bindingInventory(@Qualifier("inventoryQueue") Queue invetoryQueue, TopicExchange orderExchange) {
    return BindingBuilder
      .bind(invetoryQueue)
      .to(orderExchange)
      .with(ORDER_STOCK_PATTERN);
  }

  @Bean
  public Binding bindingNotification(@Qualifier("notificationQueue") Queue notificationQueue, TopicExchange orderExchange) {
    return BindingBuilder
      .bind(notificationQueue)
      .to(orderExchange)
      .with(ORDER_EVENT_PATTERN);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return new Jackson2JsonMessageConverter(objectMapper);
  }
}
