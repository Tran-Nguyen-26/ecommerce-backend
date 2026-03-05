package com.ttn.ecommerce.modules.catalog.api;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.catalog.application.CatalogQueryService;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

  private final CatalogQueryService catalogQueryService;

  @GetMapping
  public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
        @RequestParam(required = false) UUID categoryId,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt,desc") String sort) {

    String[] sortParts = sort.split(",");
    Sort.Direction dir = sortParts.length > 1
      && sortParts[1].equalsIgnoreCase("asc")
      ? Sort.Direction.ASC : Sort.Direction.DESC;
    Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortParts[0]));

    return ResponseEntity.ok(
      ApiResponse.ok(catalogQueryService.getProducts(categoryId, search, pageable)));
  }

  @GetMapping("/{slug}")
  public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
        @PathVariable String slug) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogQueryService.getProductBySlug(slug)));
  }

  @GetMapping("/{slug}/stock")
  public ResponseEntity<ApiResponse<List<StockCheckResponse>>> getStock(
          @PathVariable String slug) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogQueryService.getStockBySlug(slug)));
}
}
