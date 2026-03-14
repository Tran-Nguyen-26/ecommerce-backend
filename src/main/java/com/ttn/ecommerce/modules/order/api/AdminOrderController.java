package com.ttn.ecommerce.modules.order.api;

import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.order.application.OrderService;
import com.ttn.ecommerce.modules.order.application.dto.response.OrderResponse;
import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.shared.response.ApiResponse;
import com.ttn.ecommerce.shared.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Orders", description = "Quản lý đơn hàng")
public class AdminOrderController {

  private final OrderService orderService;

  @Operation(summary = "Danh sách tất cả đơn hàng theo trang thái")
  @GetMapping
  public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAll(
          @RequestParam(required = false) Order.OrderStatus status,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "20") int size) {
    Pageable pageable = PageRequest.of(page, size);
    return ResponseEntity.ok(
      ApiResponse.ok(
        PageResponse.from(orderService.getAllOrders(status, pageable))));
  }

  @Operation(summary = "Chi tiết đơn hàng")
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.getAdminOrderById(id)));
  }

  @Operation(summary = "Cập nhật đơn hàng")
  @PutMapping("/{id}/status")
  public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
          @PathVariable UUID id,
          @RequestBody Map<String, String> body) {
    Order.OrderStatus status = Order.OrderStatus.valueOf(body.get("status"));
    String note = body.get("note");
    return ResponseEntity.ok(
      ApiResponse.ok(orderService.updateOrderStatus(id, status, note)));
  }
}