package com.ttn.ecommerce.modules.order.application.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ttn.ecommerce.modules.order.domain.Voucher;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VoucherRequest(
  @NotBlank String code,
  @NotNull  Voucher.VoucherType type,
  @NotNull  @DecimalMin("0") BigDecimal value,
  BigDecimal minOrderAmount,
  BigDecimal maxDiscount,
  Integer usageLimit,
  LocalDateTime startDate,
  LocalDateTime endDate
) {}