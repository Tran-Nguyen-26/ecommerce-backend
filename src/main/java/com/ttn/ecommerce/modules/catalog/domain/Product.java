package com.ttn.ecommerce.modules.catalog.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter
@NoArgsConstructor
@Table(
  name = "products",
  indexes = {
    @Index(name = "idx_products_slug", columnList = "slug"),
    @Index(name = "idx_products_status", columnList = "status"),
    @Index(name = "idx_products_category_id", columnList = "category_id"),
    @Index(name = "idx_products_status_deleted_at", columnList = "status, deleted_at"), // composite
    @Index(name = "idx_products_deleted_at", columnList = "deleted_at")
  }
)
public class Product extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "category_id", nullable = false)
  private Category category;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String slug;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ProductStatus status = ProductStatus.DRAFT;

  @OneToMany(mappedBy = "product",
              cascade = CascadeType.ALL,
              orphanRemoval = true,
              fetch = FetchType.LAZY)
  private List<ProductVariant> variants = new ArrayList<>();

  @OneToMany(mappedBy = "product",
              cascade = CascadeType.ALL,
              orphanRemoval = true,
              fetch = FetchType.LAZY)
  @OrderBy("sortOrder ASC")
  private List<ProductImage> images = new ArrayList<>();

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;

  public enum ProductStatus { DRAFT, ACTIVE, INACTIVE }
}