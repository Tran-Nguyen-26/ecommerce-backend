package com.ttn.ecommerce.modules.catalog.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ttn.ecommerce.modules.catalog.application.CatalogService;
import com.ttn.ecommerce.modules.catalog.application.dto.request.CategoryRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Dashboard", description = "Quản lí danh mục")
public class AdminCategoryController {

  private final CatalogService catalogService;

  @Operation(summary = "Tạo danh mục mới")
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ApiResponse<CategoryResponse>> create(
          @RequestParam String name,
          @RequestParam String slug,
          @RequestParam(required = false) UUID parentId,
          @RequestParam(defaultValue = "0") int sortOrder,
          @RequestPart(required = false) MultipartFile image) {

    CategoryRequest request = new CategoryRequest();
    request.setName(name);
    request.setSlug(slug);
    request.setParentId(parentId);
    request.setSortOrder(sortOrder);

    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(
        catalogService.createCategory(request, image),"Tạo danh mục thành công"));
  }
  
  @Operation(summary = "Cập nhật danh mục")
  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ApiResponse<CategoryResponse>> update(
          @PathVariable UUID id,
          @RequestPart("data") @Valid CategoryRequest request,
          @RequestPart(value = "image", required = false)
              MultipartFile image) {
    return ResponseEntity.ok(ApiResponse.ok(
        catalogService.updateCategory(id, request, image),
        "Cập nhật danh mục thành công"));
  }

  @Operation(summary = "Xóa danh mục")
  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(
          @PathVariable UUID id) {
    catalogService.deleteCategory(id);
    return ResponseEntity.ok(ApiResponse.ok("Xóa danh mục thành công"));
  }
}