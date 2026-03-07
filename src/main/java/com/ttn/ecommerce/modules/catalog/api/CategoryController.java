package com.ttn.ecommerce.modules.catalog.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.catalog.application.CatalogQueryService;
import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

  private final CatalogQueryService catalogQueryService;

  @GetMapping
  public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
    return ResponseEntity.ok(ApiResponse.ok(
      catalogQueryService.getAllCategories()));
  }
}