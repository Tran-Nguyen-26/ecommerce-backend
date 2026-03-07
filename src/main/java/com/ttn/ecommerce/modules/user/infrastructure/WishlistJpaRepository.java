package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.user.domain.WishlistItem;

@Repository
public interface WishlistJpaRepository extends JpaRepository<WishlistItem, UUID> {

  List<WishlistItem> findAllByUserId(UUID userId);

  boolean existsByUserIdAndProductId(UUID userId, UUID productId);

  Optional<WishlistItem> findByUserIdAndProductId(UUID userId, UUID productId);

  void deleteByUserIdAndProductId(UUID userId, UUID productId);

  long countByUserId(UUID userId);
}