package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.catalog.domain.Product;

@Repository
public interface ProductJpaRepository extends JpaRepository<Product, UUID> {

  Optional<Product> findBySlugAndDeletedAtIsNull(String slug);
  boolean existsBySlug(String slug);

  Page<Product> findAllByCategoryIdAndStatusAndDeletedAtIsNull(
    UUID categoryId,
    Product.ProductStatus status,
    Pageable pageable);

  // Tìm theo tên (search)
  Page<Product> findAllByNameContainingIgnoreCaseAndStatusAndDeletedAtIsNull(
    String name,
    Product.ProductStatus status,
    Pageable pageable);

  Page<Product> findAllByStatusAndDeletedAtIsNull(
    Product.ProductStatus status,
    Pageable pageable);
}