package com.ttn.ecommerce.modules.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "order_items",
  indexes = {
    @Index(name = "idx_order_items_order_id", columnList = "order_id"),
    @Index(name = "idx_order_items_sku", columnList = "sku")
  }
)
@Getter @Setter
@NoArgsConstructor
public class OrderItem extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @Column(nullable = false)
  private String sku;

  @Column(name = "product_id")   // ← thêm field này
  private UUID productId;

  // ── Snapshot — không FK sang catalog ──────────────────
  @Column(name = "product_name", nullable = false)
  private String productName;

  @Column(name = "variant_name")
  private String variantName;

  @Column(name = "image_url")
  private String imageUrl;

  @Column(name = "unit_price", nullable = false,
          precision = 18, scale = 2)
  private BigDecimal unitPrice;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "total_price", nullable = false,
          precision = 18, scale = 2)
  private BigDecimal totalPrice;
}