package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.OrderStatusHistory;

@Repository
public interface OrderStatusHistoryJpaRepository extends JpaRepository<OrderStatusHistory, UUID> {
  List<OrderStatusHistory> findAllByOrderIdOrderByCreatedAtAsc(UUID orderId);
}