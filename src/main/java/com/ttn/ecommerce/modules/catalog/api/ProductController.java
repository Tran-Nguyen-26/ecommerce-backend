package com.ttn.ecommerce.modules.catalog.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.catalog.application.CatalogQueryService;
import com.ttn.ecommerce.modules.catalog.application.RecommendationService;
import com.ttn.ecommerce.modules.catalog.application.dto.request.ProductSearchRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.RecommendedProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.RecommendedSectionResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;
import com.ttn.ecommerce.shared.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Xem sản phẩm, tìm kiếm, gợi ý")
public class ProductController {

  private final CatalogQueryService catalogQueryService;
  private final RecommendationService recommendationService;

  @Operation(summary = "Tìm kiếm sản phẩm", description = "Filter theo keyword, category, giá")
  @GetMapping
  public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
        // Filter params
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) UUID categoryId,
        @RequestParam(required = false) String categorySlug,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(required = false) Double minRating,
        @RequestParam(required = false) Boolean inStockOnly,

        // Pagination
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "20") int size,

        // Sort: createdAt,desc | price,asc | rating,desc | sold,desc
        @RequestParam(defaultValue = "createdAt,desc") String sort) {

    ProductSearchRequest request = new ProductSearchRequest(
      keyword, categoryId, categorySlug,
      minPrice, maxPrice,
      minRating, inStockOnly);

    Pageable pageable = buildPageable(page, size, sort);

    return ResponseEntity.ok(ApiResponse.ok(
      PageResponse.from(catalogQueryService.getProducts(request, pageable))));
  }

  private Pageable buildPageable(int page, int size, String sort) {
    String[] parts = sort.split(",");
    String field = parts[0];
    Sort.Direction dir = parts.length > 1
      && parts[1].equalsIgnoreCase("asc")
      ? Sort.Direction.ASC
      : Sort.Direction.DESC;

    // Map sort field → DB column
    String sortField = switch (field) {
      case "price"     -> "variants.price";
      case "createdAt" -> "createdAt";
      case "name"      -> "name";
      default          -> "createdAt";
    };

    return PageRequest.of(page, size,
      Sort.by(dir, sortField));
  }

  // ── Recommended — trang chủ : đã login ───────────────────────
  @Operation(summary = "Sản phẩm gợi ý trang chủ")
  @GetMapping("/recommended")
  public ResponseEntity<ApiResponse<RecommendedSectionResponse>> getRecommended(Authentication auth) {

    UUID userId = null;
    if (auth != null && auth.isAuthenticated()) {
      userId = AuthUtils.getCurrentUserId(auth);
    }

    return ResponseEntity.ok(ApiResponse.ok(
      recommendationService.getRecommended(userId)));
  }

  // ── Related — trang chi tiết sản phẩm : chưa login ────────────
  @Operation(summary = "Sản phẩm liên quan")
  @GetMapping("/{slug}/related")
  public ResponseEntity<ApiResponse<List<RecommendedProductResponse>>> getRelated(
          @PathVariable String slug) {
    return ResponseEntity.ok(ApiResponse.ok(
      recommendationService.getRelated(slug)));
  }

  @Operation(summary = "Chi tiết sản phẩm theo slug")
  @GetMapping("/{slug}")
  public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
        @PathVariable String slug) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogQueryService.getProductBySlug(slug)));
  }

  @Operation(summary = "Tồn kho theo slug")
  @GetMapping("/{slug}/stock")
  public ResponseEntity<ApiResponse<List<StockCheckResponse>>> getStock(
          @PathVariable String slug) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogQueryService.getStockBySlug(slug)));
  }
}
