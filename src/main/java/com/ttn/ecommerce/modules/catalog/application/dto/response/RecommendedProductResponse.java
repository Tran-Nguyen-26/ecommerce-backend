package com.ttn.ecommerce.modules.catalog.application.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record RecommendedProductResponse(
  UUID       productId,
  String     name,
  String     slug,
  String     imageUrl,
  BigDecimal minPrice,
  String     reason    // "BESTSELLER", "NEW", "RELATED", "WISHLIST_BASED"
) {}