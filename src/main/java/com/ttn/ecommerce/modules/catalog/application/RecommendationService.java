package com.ttn.ecommerce.modules.catalog.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.catalog.application.dto.response.RecommendedProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.RecommendedSectionResponse;
import com.ttn.ecommerce.modules.catalog.application.port.RecommendationPort;
import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductImage;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationService {

  private final ProductJpaRepository productRepository;
  private final RecommendationPort   recommendationPort;

  private static final int SECTION_SIZE = 8;

  public RecommendedSectionResponse getRecommended(UUID userId) {
    return new RecommendedSectionResponse(
      getBestSellers(),
      getNewArrivals(),
      userId != null
          ? getForYou(userId)
          : List.of()
    );
  }

  private List<RecommendedProductResponse> getBestSellers() {
    return enrichProducts(
      productRepository.findBestSellers(
          PageRequest.of(0, SECTION_SIZE)).getContent(),
      "BESTSELLER");
  }

  private List<RecommendedProductResponse> getNewArrivals() {
      return enrichProducts(
          productRepository.findAllByStatusAndDeletedAtIsNull(
              Product.ProductStatus.ACTIVE,
              PageRequest.of(0, SECTION_SIZE,
                  Sort.by(Sort.Direction.DESC, "createdAt")))
              .getContent(),
          "NEW");
  }

  private List<RecommendedProductResponse> getForYou(UUID userId) {
    List<UUID> wishlistIds = recommendationPort.getWishlistProductIds(userId);

    if (wishlistIds.isEmpty()) return List.of();

    Set<UUID> categoryIds = productRepository
      .findAllById(wishlistIds)
      .stream()
      .map(p -> p.getCategory().getId())
      .collect(Collectors.toSet());

    return enrichProducts(
      productRepository
        .findAllByStatusAndDeletedAtIsNull(
            Product.ProductStatus.ACTIVE,
            PageRequest.of(0, SECTION_SIZE * 2,
                Sort.by("createdAt")))
        .getContent()
        .stream()
        .filter(p -> categoryIds.contains(
            p.getCategory().getId()))
        .filter(p -> !wishlistIds.contains(
            p.getId()))
        .limit(SECTION_SIZE)
        .toList(),
    "FOR_YOU");
  }

  public List<RecommendedProductResponse> getRelated(String slug) {
    Product product = productRepository
      .findBySlugAndDeletedAtIsNull(slug)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

    return enrichProducts(
      productRepository.findRelatedProducts(
          product.getCategory().getId(),
          product.getId(),
          PageRequest.of(0, SECTION_SIZE)),
      "RELATED");
  }

  // ── Enrich — không cần review ─────────────────────
  private List<RecommendedProductResponse> enrichProducts(List<Product> products, String reason) {
    return products.stream()
      .map(p -> {
        BigDecimal minPrice = p.getVariants()
          .stream()
          .filter(v -> v.getStatus() == ProductVariant.VariantStatus.ACTIVE)
          .map(ProductVariant::getPrice)
          .min(BigDecimal::compareTo)
          .orElse(BigDecimal.ZERO);

        String imageUrl = p.getImages().stream()
          .findFirst()
          .map(ProductImage::getUrl)
          .orElse(null);

        return new RecommendedProductResponse(
          p.getId(),
          p.getName(),
          p.getSlug(),
          imageUrl,
          minPrice,
          reason
        );
      })
      .toList();
  }
}