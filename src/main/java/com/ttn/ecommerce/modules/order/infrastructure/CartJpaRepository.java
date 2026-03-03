package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.Cart;

@Repository
public interface CartJpaRepository extends JpaRepository<Cart, UUID> {
  Optional<Cart> findByUserId(UUID userId);
}