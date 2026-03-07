package com.ttn.ecommerce.modules.user.domain;

import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "wishlist_items",
    indexes = {
      @Index(name = "idx_wishlist_user_id",
              columnList = "user_id"),
      @Index(name = "idx_wishlist_user_product",
              columnList = "user_id, product_id",
              unique = true)  // 1 user - 1 like - 1 product
    }
)
@Getter @Setter
@NoArgsConstructor
public class WishlistItem extends BaseEntity {

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;
}