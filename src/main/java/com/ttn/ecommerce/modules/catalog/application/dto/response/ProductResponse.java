package com.ttn.ecommerce.modules.catalog.application.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductImage;

public record ProductResponse(
  UUID id,
  String name,
  String slug,
  String description,
  String categoryName,
  String status,
  List<VariantResponse> variants,
  List<String> images,
  LocalDateTime createdAt
) {
  public static ProductResponse from(Product p) {
    return new ProductResponse(
      p.getId(), p.getName(), p.getSlug(),
      p.getDescription(),
      p.getCategory().getName(),
      p.getStatus().name(),
      p.getVariants().stream().map(VariantResponse::from).toList(),
      p.getImages().stream().map(ProductImage::getUrl).toList(),
      p.getCreatedAt()
    );
  }
}