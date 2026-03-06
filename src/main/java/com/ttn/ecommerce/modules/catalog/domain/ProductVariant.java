package com.ttn.ecommerce.modules.catalog.domain;

import java.math.BigDecimal;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
  name = "product_variants",
  indexes = {
    @Index(name = "idx_variants_sku", columnList = "sku"),
    @Index(name = "idx_variants_product_id", columnList = "product_id"),
    @Index(name = "idx_variants_status", columnList = "status")
  }
)
@Getter @Setter
@NoArgsConstructor
public class ProductVariant extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @Column(nullable = false, unique = true)
  private String sku;              // key kết nối với Inventory

  private String name;             // "Đỏ / XL"

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private String attributes;       // {"color":"red","size":"XL"}

  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal price;

  @Column(name = "original_price", precision = 18, scale = 2)
  private BigDecimal originalPrice;

  @Column(name = "image_url")
  private String imageUrl;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private VariantStatus status = VariantStatus.ACTIVE;

  public enum VariantStatus { ACTIVE, INACTIVE }
}