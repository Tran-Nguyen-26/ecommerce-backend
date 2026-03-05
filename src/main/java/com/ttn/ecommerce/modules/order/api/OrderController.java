package com.ttn.ecommerce.modules.order.api;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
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

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;
  private final VoucherService voucherService;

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

  @GetMapping
  public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
          Authentication auth,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "10") int size) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    Pageable pageable = PageRequest.of(page, size);
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.getMyOrders(userId, pageable)));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
          Authentication auth,
          @PathVariable UUID id) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.getOrderById(id, userId)));
  }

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
  @PostMapping("/validate-voucher")
  public ResponseEntity<ApiResponse<VoucherValidateResponse>> validateVoucher(
          @RequestBody Map<String, String> body) {
    String code     = body.get("code");
    BigDecimal subtotal = new BigDecimal(body.get("subtotal"));
    return ResponseEntity.ok(ApiResponse.ok(
        voucherService.validate(code, subtotal)));
  }
}