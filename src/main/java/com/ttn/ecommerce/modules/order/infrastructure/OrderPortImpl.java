package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.payment.application.port.OrderPort;
import com.ttn.ecommerce.shared.event.EventItemInfo;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrderPortImpl implements OrderPort {

  private final OrderJpaRepository orderRepository;
  private final OrderItemJpaRepository orderItemRepository;

  @Override
  public OrderSnapshot getOrder(UUID orderId) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    List<EventItemInfo> items = orderItemRepository
      .findAllByOrderId(orderId)
      .stream()
      .map(i -> new EventItemInfo(i.getSku(), i.getQuantity()))
      .toList();

    return new OrderSnapshot(
      order.getId(),
      order.getUserId(),
      order.getTotalAmount(),
      order.getStatus().name(),
      items
    );
  }
}