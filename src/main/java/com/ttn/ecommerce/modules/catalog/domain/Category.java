package com.ttn.ecommerce.modules.catalog.domain;

import java.util.ArrayList;
import java.util.List;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "categories",
  indexes = {
    @Index(name = "idx_categories_slug", columnList = "slug", unique = true),
    @Index(name = "idx_categories_parent_id", columnList = "parent_id"),
    @Index(name = "idx_categories_status", columnList = "status")
  }
) 
@Getter @Setter
@NoArgsConstructor
public class Category extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id")
  private Category parent;         // self-ref

  @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
  private List<Category> children = new ArrayList<>();

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String slug;

  @Column(name = "image_url")
  private String imageUrl;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder = 0;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private CategoryStatus status = CategoryStatus.ACTIVE;

  public enum CategoryStatus { ACTIVE, INACTIVE }
}