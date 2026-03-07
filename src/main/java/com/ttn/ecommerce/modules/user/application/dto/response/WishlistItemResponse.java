package com.ttn.ecommerce.modules.user.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record WishlistItemResponse(
  UUID      id,
  UUID      productId,
  String    productName,
  String    productSlug,
  String    imageUrl,
  BigDecimal minPrice,   // giá thấp nhất của variant
  double    avgRating,
  LocalDateTime addedAt
) {}