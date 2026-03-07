package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.review.application.port.OrderPort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReviewOrderPortImpl implements OrderPort {

  private final OrderJpaRepository orderRepository;

  @Override
  public OrderSnapshot getOrder(UUID orderId, UUID userId) {
    Order order = orderRepository.findById(orderId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    if (!order.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    List<ItemInfo> items = order.getItems().stream()
      .map(i -> new ItemInfo(i.getSku(), i.getProductId()))
      .toList();

    return new OrderSnapshot(
      order.getId(),
      order.getUserId(),
      order.getStatus().name(),
      items
    );
  }
}