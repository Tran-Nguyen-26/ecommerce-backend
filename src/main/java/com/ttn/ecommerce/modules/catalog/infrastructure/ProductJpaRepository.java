package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.catalog.domain.Product;

@Repository
public interface ProductJpaRepository 
    extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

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
  
  // sort theo bán chạy 
  @Query("SELECT p FROM Product p " +
           "LEFT JOIN OrderItem oi ON oi.productName = p.name " +
           "LEFT JOIN Order o ON o.id = oi.order.id " +
           "AND o.status = 'DELIVERED' " +
           "WHERE p.status = 'ACTIVE' " +
           "AND p.deletedAt IS NULL " +
           "GROUP BY p.id " +
           "ORDER BY COUNT(oi.id) DESC")
  Page<Product> findBestSellers(Pageable pageable);

  // Sản phẩm cùng category (loại trừ product hiện tại)
  @Query("SELECT p FROM Product p " +
          "WHERE p.category.id = :categoryId " +
          "AND p.id != :excludeId " +
          "AND p.status = 'ACTIVE' " +
          "AND p.deletedAt IS NULL")
  List<Product> findRelatedProducts(
      @Param("categoryId") UUID categoryId,
      @Param("excludeId")  UUID excludeId,
      Pageable pageable);
}