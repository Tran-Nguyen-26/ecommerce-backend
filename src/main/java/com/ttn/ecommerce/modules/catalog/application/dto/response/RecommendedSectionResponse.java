package com.ttn.ecommerce.modules.catalog.application.dto.response;

import java.util.List;

public record RecommendedSectionResponse(
  List<RecommendedProductResponse> bestSellers,  // top bán chạy
  List<RecommendedProductResponse> newArrivals,  // mới nhất
  List<RecommendedProductResponse> forYou        // dựa trên wishlist
) {}