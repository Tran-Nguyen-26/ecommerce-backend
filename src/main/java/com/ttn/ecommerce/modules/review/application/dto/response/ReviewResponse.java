package com.ttn.ecommerce.modules.review.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.review.domain.Review;

public record ReviewResponse(
  UUID id,
  UUID productId,
  UUID userId,
  String userFullName,    // snapshot
  int rating,
  String comment,
  String status,
  LocalDateTime createdAt
) {
  public static ReviewResponse from(Review review, String userFullName) {
    return new ReviewResponse(
      review.getId(),
      review.getProductId(),
      review.getUserId(),
      userFullName,
      review.getRating(),
      review.getComment(),
      review.getStatus().name(),
      review.getCreatedAt()
    );
  }
}