package com.ttn.ecommerce.modules.review.domain;

import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Table;
import jakarta.persistence.Index;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "reviews",
  indexes = {
    @Index(name = "idx_reviews_product_id",
            columnList = "product_id"),
    @Index(name = "idx_reviews_user_id",
            columnList = "user_id"),
    @Index(name = "idx_reviews_product_id_user_id",
            columnList = "product_id, user_id",
            unique = true)  // 1 user chỉ review 1 product 1 lần (có thể chỉnh sửa)
  }
)
@Getter @Setter
@NoArgsConstructor
public class Review extends BaseEntity {

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Column(name = "order_id", nullable = false)
  private UUID orderId;      // phải có order DELIVERED

  // Rating 1-5 sao
  @Column(nullable = false)
  @Min(1) @Max(5)
  private int rating;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ReviewStatus status = ReviewStatus.VISIBLE;

  public enum ReviewStatus { VISIBLE, HIDDEN }
}