package com.ttn.ecommerce.modules.order.api;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.order.application.OrderService;
import com.ttn.ecommerce.modules.order.application.VoucherService;
import com.ttn.ecommerce.modules.order.application.dto.response.OrderResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.VoucherValidateResponse;
import com.ttn.ecommerce.modules.order.application.dto.request.PlaceOrderRequest;
import com.ttn.ecommerce.shared.response.ApiResponse;
import com.ttn.ecommerce.shared.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Đặt hàng, xem đơn hàng")
@SecurityRequirement(name = "Bearer Authentication")
public class OrderController {

  private final OrderService orderService;
  private final VoucherService voucherService;

  @Operation(summary = "Tạo đơn hàng mới")
  @PostMapping
  public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
          Authentication auth,
          @Valid @RequestBody PlaceOrderRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok(
              orderService.placeOrder(userId, request),
              "Đặt hàng thành công"));
  }

  @Operation(summary = "Xem danh sách đơn hàng của tôi")
  @GetMapping
  public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getMyOrders(
          Authentication auth,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "10") int size) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    Pageable pageable = PageRequest.of(page, size);
    return ResponseEntity.ok(
      ApiResponse.ok(
        PageResponse.from(orderService.getMyOrders(userId, pageable))));
  }

  @Operation(summary = "Chi tiết đơn hàng")
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
          Authentication auth,
          @PathVariable UUID id) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.getOrderById(id, userId)));
  }

  @Operation(summary = "Hủy đơn hàng")
  @PostMapping("/{id}/cancel")
  public ResponseEntity<ApiResponse<OrderResponse>> cancel(
          Authentication auth,
          @PathVariable UUID id) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
        ApiResponse.ok(
            orderService.cancelOrder(id, userId),
            "Hủy đơn hàng thành công"));
  }

  // Customer validate voucher trước khi đặt hàng
  @Operation(summary = "Kiếm tra voucher trước khi đăt hàng")
  @PostMapping("/validate-voucher")
  public ResponseEntity<ApiResponse<VoucherValidateResponse>> validateVoucher(
          @RequestBody Map<String, String> body) {
    String code     = body.get("code");
    BigDecimal subtotal = new BigDecimal(body.get("subtotal"));
    return ResponseEntity.ok(ApiResponse.ok(
        voucherService.validate(code, subtotal)));
  }
}