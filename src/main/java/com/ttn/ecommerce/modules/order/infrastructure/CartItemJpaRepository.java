package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.CartItem;

@Repository
public interface CartItemJpaRepository extends JpaRepository<CartItem, UUID> {
  Optional<CartItem> findByCartIdAndSku(UUID cartId, String sku);
  void deleteByCartIdAndSku(UUID cartId, String sku);
  List<CartItem> findAllByCartId(UUID id);
}