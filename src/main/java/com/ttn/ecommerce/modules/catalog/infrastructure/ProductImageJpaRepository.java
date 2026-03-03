package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.catalog.domain.ProductImage;

@Repository
public interface ProductImageJpaRepository extends JpaRepository<ProductImage, UUID> {

  List<ProductImage> findAllByProductIdOrderBySortOrderAsc(UUID productId);
}