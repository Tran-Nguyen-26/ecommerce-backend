package com.ttn.ecommerce.modules.order.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "carts")
@Getter @Setter
@NoArgsConstructor
public class Cart extends BaseEntity {

  @Column(name = "user_id", nullable = false, unique = true)
  private UUID userId;   // UNIQUE: 1 user 1 cart

  @OneToMany(mappedBy = "cart",
              cascade = CascadeType.ALL,
              orphanRemoval = true,
              fetch = FetchType.LAZY)
  private List<CartItem> items = new ArrayList<>();

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;
}