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
import com.ttn.ecommerce.modules.catalog.application.dto.ProductRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.ProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.VariantRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.VariantResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

  private final CatalogService catalogService;

  @PostMapping
  public ResponseEntity<ApiResponse<ProductResponse>> create(
          @Valid @RequestBody ProductRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(catalogService.createProduct(request),"Tạo sản phẩm thành công"));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<ProductResponse>> update(
          @PathVariable UUID id,
          @Valid @RequestBody ProductRequest request) {
    return ResponseEntity.ok(
      ApiResponse.ok(catalogService.updateProduct(id, request)));
  }

  @PostMapping("/{id}/variants")
  public ResponseEntity<ApiResponse<VariantResponse>> addVariant(
          @PathVariable UUID id,
          @Valid @RequestBody VariantRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(catalogService.addVariant(id, request)));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
    catalogService.deleteProduct(id);
    return ResponseEntity.ok(ApiResponse.ok("Xóa sản phẩm thành công"));
  }
}