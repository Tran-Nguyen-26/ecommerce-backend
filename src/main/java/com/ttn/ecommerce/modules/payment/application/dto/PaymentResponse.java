package com.ttn.ecommerce.modules.payment.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.payment.domain.Payment;

public record PaymentResponse(
  UUID id,
  UUID orderId,
  BigDecimal amount,
  String method,
  String status,
  String paymentUrl,    // null nếu COD
  String providerTxId,
  LocalDateTime paidAt,
  LocalDateTime createdAt
) {
  public static PaymentResponse from(Payment p, String paymentUrl) {
    return new PaymentResponse(
      p.getId(), p.getOrderId(), p.getAmount(),
      p.getMethod().name(), p.getStatus().name(),
      paymentUrl, p.getProviderTxId(),
      p.getPaidAt(), p.getCreatedAt()
    );
  }

  public static PaymentResponse from(Payment p) {
    return from(p, null);
  }
}