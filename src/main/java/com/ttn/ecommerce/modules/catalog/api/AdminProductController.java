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

import com.ttn.ecommerce.modules.catalog.application.ProductService;
import com.ttn.ecommerce.modules.catalog.application.dto.request.ProductRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.request.VariantRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.VariantResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Product", description = "Quản lí sản phẩm")
public class AdminProductController {

  private final ProductService productService;

  @Operation(summary = "Tạo sản phẩm mới")
  @PostMapping
  public ResponseEntity<ApiResponse<ProductResponse>> create(
          @Valid @RequestBody ProductRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(productService.createProduct(request),"Tạo sản phẩm thành công"));
  }

  @Operation(summary = "Cập nhật sản phẩm")
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<ProductResponse>> update(
          @PathVariable UUID id,
          @Valid @RequestBody ProductRequest request) {
    return ResponseEntity.ok(
      ApiResponse.ok(productService.updateProduct(id, request)));
  }

  @Operation(summary = "Thêm dòng sản phẩm")
  @PostMapping("/{id}/variants")
  public ResponseEntity<ApiResponse<VariantResponse>> addVariant(
          @PathVariable UUID id,
          @Valid @RequestBody VariantRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(productService.addVariant(id, request)));
  }

  @Operation(summary = "Xóa sản phẩm")
  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
    productService.deleteProduct(id);
    return ResponseEntity.ok(ApiResponse.ok("Xóa sản phẩm thành công"));
  }
}