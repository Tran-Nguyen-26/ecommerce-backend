package com.ttn.ecommerce.modules.user.application.port;

import java.math.BigDecimal;
import java.util.UUID;

public interface CatalogPort {

  ProductSnapshot getProduct(UUID productId);

  record ProductSnapshot(
    UUID       productId,
    String     name,
    String     slug,
    String     imageUrl,
    BigDecimal minPrice  // giá thấp nhất trong variants
  ) {}
}