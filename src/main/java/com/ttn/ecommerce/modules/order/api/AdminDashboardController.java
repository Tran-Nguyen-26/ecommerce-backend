package com.ttn.ecommerce.modules.order.api;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.order.application.DashboardService;
import com.ttn.ecommerce.modules.order.application.dto.response.DashboardOverviewResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.DashboardRevenueResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.TopProductResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Dashboard")
public class AdminDashboardController {

  private final DashboardService dashboardService;

  // Tổng quan
  @Operation(summary = "Tổng quan sản phẩm")
  @GetMapping("/overview")
  public ResponseEntity<ApiResponse<DashboardOverviewResponse>> getOverview() {
    return ResponseEntity.ok(ApiResponse.ok(dashboardService.getOverview()));
  }

  // Doanh thu theo khoảng thời gian
  @Operation(summary = "Doanh thu theo khoảng thời gian")
  @GetMapping("/revenue")
  public ResponseEntity<ApiResponse<DashboardRevenueResponse>> getRevenue(
            @RequestParam @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE_TIME)
                LocalDateTime from,
            @RequestParam @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE_TIME)
                LocalDateTime to) {
    return ResponseEntity.ok(ApiResponse.ok(dashboardService.getRevenue(from, to)));
  }

  // Top sản phẩm bán chạy
  @Operation(summary = "Top sản phẩm bán chạy")
  @GetMapping("/top-products")
  public ResponseEntity<ApiResponse<List<TopProductResponse>>> getTopProducts(
              @RequestParam(defaultValue = "10") int limit,
              @RequestParam @DateTimeFormat(
                  iso = DateTimeFormat.ISO.DATE_TIME)
                  LocalDateTime from,
              @RequestParam @DateTimeFormat(
                  iso = DateTimeFormat.ISO.DATE_TIME)
                  LocalDateTime to) {
    return ResponseEntity.ok(ApiResponse.ok(
      dashboardService.getTopProducts(limit, from, to)));
  }

  // Phân bố đơn theo status
  @Operation(summary = "Phân bố đơn theo trạng thái")
  @GetMapping("/orders/summary")
  public ResponseEntity<ApiResponse<Map<String, Long>>> getOrderSummary() {
    return ResponseEntity.ok(ApiResponse.ok(
      dashboardService.getOrderStatusSummary()));
  }
}