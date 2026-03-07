package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant.VariantStatus;

@Repository
public interface ProductVariantJpaRepository extends JpaRepository<ProductVariant, UUID> {

  List<ProductVariant> findAllByProductId(UUID productId);
  Optional<ProductVariant> findBySku(String sku);
  boolean existsBySku(String sku);
  Optional<ProductVariant> findAllByProductIdAndStatus(UUID productId, VariantStatus active);
}