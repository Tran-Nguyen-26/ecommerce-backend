package com.ttn.ecommerce.modules.payment.api;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.payment.application.PaymentService;
import com.ttn.ecommerce.modules.payment.application.dto.InitiatePaymentRequest;
import com.ttn.ecommerce.modules.payment.application.dto.PaymentResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "Thanh toán đơn hàng")
public class PaymentController {

  private final PaymentService paymentService;

  @Operation(summary = "Khởi tạo thanh toán")
  @PostMapping("/{orderId}/initiate")
  public ResponseEntity<ApiResponse<PaymentResponse>> initiate(
          @PathVariable UUID orderId,
          @Valid @RequestBody InitiatePaymentRequest request,
          HttpServletRequest httpRequest) {

    String ip = getClientIp(httpRequest);
    return ResponseEntity.ok(ApiResponse.ok(
      paymentService.initiatePayment(orderId, request, ip)));
  }

  @Operation(summary = "Thông tin thanh toán")
  @GetMapping("/{orderId}")
  public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
          @PathVariable UUID orderId) {
    return ResponseEntity.ok(
      ApiResponse.ok(paymentService.getPayment(orderId)));
  }

  private String getClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    return (ip == null || ip.isBlank())
      ? request.getRemoteAddr() : ip;
  }
}