package com.ttn.ecommerce.modules.review.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.review.domain.Review;

@Repository
public interface ReviewJpaRepository extends JpaRepository<Review, UUID> {

  Page<Review> findAllByProductIdAndStatus(UUID productId, Review.ReviewStatus status, Pageable pageable);

  boolean existsByProductIdAndUserId(UUID productId, UUID userId);

  boolean existsByOrderIdAndUserId(UUID orderId, UUID userId);

  // Tính avg rating cho 1 product
  @Query("SELECT AVG(r.rating) FROM Review r " +
          "WHERE r.productId = :productId " +
          "AND r.status = 'VISIBLE'")
  Optional<Double> findAvgRatingByProductId(@Param("productId") UUID productId);

  // Lấy avg rating cho nhiều product cùng lúc
  @Query("SELECT r.productId, AVG(r.rating) " +
        "FROM Review r " +
        "WHERE r.productId IN :productIds " +
        "AND r.status = 'VISIBLE' " +
        "GROUP BY r.productId")
  List<Object[]> findAvgRatingByProductIds(
      @Param("productIds") List<UUID> productIds);

  // Đếm số review theo rating
  @Query("SELECT r.rating, COUNT(r) FROM Review r " +
          "WHERE r.productId = :productId " +
          "AND r.status = 'VISIBLE' " +
          "GROUP BY r.rating " +
          "ORDER BY r.rating DESC")
  List<Object[]> countByRatingForProduct(@Param("productId") UUID productId);

  Page<Review> findAllByUserId(UUID userId, Pageable pageable);
}