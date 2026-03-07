package com.ttn.ecommerce.modules.review.application.dto.response;

import java.util.Map;
import java.util.UUID;

public record ProductRatingResponse(
  UUID productId,
  double avgRating,        // 4.5
  int totalReviews,        // 120
  Map<Integer, Long> ratingDistribution  // {5:80, 4:25, 3:10, 2:3, 1:2}
) {}