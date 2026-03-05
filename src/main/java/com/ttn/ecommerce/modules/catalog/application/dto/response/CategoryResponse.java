package com.ttn.ecommerce.modules.catalog.application.dto.response;

import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.modules.catalog.domain.Category;

public record CategoryResponse(
  UUID id,
  String name,
  String slug,
  String imageUrl,
  int sortOrder,
  List<CategoryResponse> children   // cây đệ quy
) {
  public static CategoryResponse from(Category category) {
    return new CategoryResponse(
      category.getId(),
      category.getName(),
      category.getSlug(),
      category.getImageUrl(),
      category.getSortOrder(),
      category.getChildren().stream()
        .filter(c -> c.getStatus() == Category.CategoryStatus.ACTIVE)
        .map(CategoryResponse::from)
        .toList()
    );
  }
}