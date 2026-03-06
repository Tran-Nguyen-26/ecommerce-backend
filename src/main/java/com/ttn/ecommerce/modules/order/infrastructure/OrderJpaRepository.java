package com.ttn.ecommerce.modules.order.infrastructure;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.Order;

@Repository
public interface OrderJpaRepository extends JpaRepository<Order, UUID> {

  Page<Order> findAllByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

  Page<Order> findAllByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);
  
  List<Order> findAllByStatusAndCreatedAtBefore(Order.OrderStatus status, LocalDateTime before);
}
