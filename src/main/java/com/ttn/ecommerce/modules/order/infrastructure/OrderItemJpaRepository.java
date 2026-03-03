package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.OrderItem;

@Repository
public interface OrderItemJpaRepository extends JpaRepository<OrderItem, UUID> {
  List<OrderItem> findAllByOrderId(UUID orderId);
}