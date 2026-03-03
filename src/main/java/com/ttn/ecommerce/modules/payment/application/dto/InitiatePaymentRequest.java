package com.ttn.ecommerce.modules.payment.application.dto;

import com.ttn.ecommerce.modules.payment.domain.Payment;

import jakarta.validation.constraints.NotNull;

public record InitiatePaymentRequest(
  @NotNull Payment.PaymentMethod method
) {}