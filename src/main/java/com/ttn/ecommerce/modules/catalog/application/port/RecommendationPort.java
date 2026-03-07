package com.ttn.ecommerce.modules.catalog.application.port;

import java.util.List;
import java.util.UUID;

public interface RecommendationPort {

  List<UUID> getWishlistProductIds(UUID userId);
}