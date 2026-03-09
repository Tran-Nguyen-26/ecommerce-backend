package com.ttn.ecommerce.modules.order.api;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.order.application.OrderService;
import com.ttn.ecommerce.modules.order.application.dto.request.AddToCartRequest;
import com.ttn.ecommerce.modules.order.application.dto.response.CartResponse;
import com.ttn.ecommerce.modules.order.application.dto.request.UpdateCartRequest;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Quản lý giỏ hàng")
public class CartController {

  private final OrderService orderService;

  @Operation(summary = "Thông tin giỏ hàng")
  @GetMapping
  public ResponseEntity<ApiResponse<CartResponse>> getCart(Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(orderService.getCart(userId)));
  }

  @Operation(summary = "Thêm sản phẩm vào giỏ hàng")
  @PostMapping("/items")
  public ResponseEntity<ApiResponse<CartResponse>> addItem(
          Authentication auth,
          @Valid @RequestBody AddToCartRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.addToCart(userId, request)));
  }

  @Operation(summary = "Chỉnh sửa số lượng sản phẩm trong giỏ hàng")
  @PutMapping("/items/{sku}")
  public ResponseEntity<ApiResponse<CartResponse>> updateItem(
          Authentication auth,
          @PathVariable String sku,
          @Valid @RequestBody UpdateCartRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.updateCartItem(userId, sku, request)));
  }

  @Operation(summary = "Xóa sản phẩm trong giỏ hàng")
  @DeleteMapping("/items/{sku}")
  public ResponseEntity<ApiResponse<Void>> removeItem(
          Authentication auth,
          @PathVariable String sku) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    orderService.removeFromCart(userId, sku);
    return ResponseEntity.ok(ApiResponse.ok("Đã xóa sản phẩm khỏi giỏ hàng"));
  }

  @Operation(summary = "Xóa tất cả sản phẩm trong giỏ hàng")
  @DeleteMapping
  public ResponseEntity<ApiResponse<Void>> clearCart(Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    orderService.clearCart(userId);
    return ResponseEntity.ok(ApiResponse.ok("Đã xóa giỏ hàng"));
  }
}