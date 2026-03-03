package com.ttn.ecommerce.modules.catalog.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.catalog.application.CatalogService;
import com.ttn.ecommerce.modules.catalog.application.dto.CategoryRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.CategoryResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

  private final CatalogService catalogService;

  @PostMapping
  public ResponseEntity<ApiResponse<CategoryResponse>> create(
          @Valid @RequestBody CategoryRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(
        catalogService.createCategory(request),
        "Tạo danh mục thành công"));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<CategoryResponse>> update(
          @PathVariable UUID id,
          @Valid @RequestBody CategoryRequest request) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogService.updateCategory(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
    catalogService.deleteCategory(id);
    return ResponseEntity.ok(
      ApiResponse.ok("Xóa danh mục thành công"));
  }
}