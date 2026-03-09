package com.ttn.ecommerce.modules.catalog.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.catalog.application.CatalogQueryService;
import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Danh mục sản phẩm")
public class CategoryController {

  private final CatalogQueryService catalogQueryService;

  @Operation(summary = "Xem tất cả danh mục")
  @GetMapping
  public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
    return ResponseEntity.ok(ApiResponse.ok(
      catalogQueryService.getAllCategories()));
  }
}