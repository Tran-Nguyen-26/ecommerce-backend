package com.ttn.ecommerce.modules.order.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.order.domain.Voucher;

public record VoucherResponse(
  UUID id,
  String code,
  String type,
  BigDecimal value,
  BigDecimal minOrderAmount,
  BigDecimal maxDiscount,
  Integer usageLimit,
  int usedCount,
  LocalDateTime startDate,
  LocalDateTime endDate,
  String status
) {
  public static VoucherResponse from(Voucher v) {
    return new VoucherResponse(
      v.getId(), v.getCode(), v.getType().name(),
      v.getValue(), v.getMinOrderAmount(), v.getMaxDiscount(),
      v.getUsageLimit(), v.getUsedCount(),
      v.getStartDate(), v.getEndDate(), v.getStatus().name());
  }
}