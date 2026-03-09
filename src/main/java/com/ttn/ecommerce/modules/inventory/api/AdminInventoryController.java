package com.ttn.ecommerce.modules.inventory.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.inventory.application.dto.response.StockResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockTransactionResponse;
import com.ttn.ecommerce.modules.inventory.application.InventoryService;
import com.ttn.ecommerce.modules.inventory.application.dto.request.StockUpdateRequest;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "ADMIN - Inventory", description = "Quản lý hàng tồn kho sản phẩm")
public class AdminInventoryController {

  private final InventoryService inventoryService;


  @Operation(summary = "Danh sách toàn bộ hàng tồn kho")
  @GetMapping
  public ResponseEntity<ApiResponse<List<StockResponse>>> getAll() {
    return ResponseEntity.ok(
      ApiResponse.ok(inventoryService.getAllStock()));
  }

  @Operation(summary = "Thông tin hàng tồn kho theo sku")
  @GetMapping("/{sku}")
  public ResponseEntity<ApiResponse<StockResponse>> getStock(@PathVariable String sku) {
    return ResponseEntity.ok(
        ApiResponse.ok(inventoryService.getStock(sku)));
  }

  // Admin tạo stock cho SKU mới
  @Operation(summary = "Thêm kho cho sản phẩm sku mới")
  @PostMapping("/{sku}")
  public ResponseEntity<ApiResponse<StockResponse>> createStock(@PathVariable String sku) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(inventoryService.createStock(sku),"Tạo stock thành công"));
  }

  // Admin nhập hàng / điều chỉnh
  @Operation(summary = "Điều chỉnh hàng tồn kho")
  @PutMapping("/{sku}")
  public ResponseEntity<ApiResponse<StockResponse>> updateStock(
          @PathVariable String sku,
          @Valid @RequestBody StockUpdateRequest request) {
    return ResponseEntity.ok(
      ApiResponse.ok(inventoryService.updateStock(sku, request)));
  }

  @Operation(summary = "Lịch sử thay đổi tồn kho")
  @GetMapping("/{sku}/transactions")
  public ResponseEntity<ApiResponse<List<StockTransactionResponse>>> getTransactions(
          @PathVariable String sku) {
    return ResponseEntity.ok(
      ApiResponse.ok(inventoryService.getTransactions(sku)));
  }
}