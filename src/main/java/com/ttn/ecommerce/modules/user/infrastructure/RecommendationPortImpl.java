package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.catalog.application.port.RecommendationPort;
import com.ttn.ecommerce.modules.user.domain.WishlistItem;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RecommendationPortImpl implements RecommendationPort {

  private final WishlistJpaRepository wishlistJpaRepository;

  @Override
  public List<UUID> getWishlistProductIds(UUID userId) {
    return wishlistJpaRepository
      .findAllByUserId(userId)
      .stream()
      .map(WishlistItem::getProductId)
      .toList();
  }
}