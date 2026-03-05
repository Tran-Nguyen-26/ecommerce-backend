package com.ttn.ecommerce.modules.order.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vouchers")
@Getter @Setter
@NoArgsConstructor
public class Voucher extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String code;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private VoucherType type;          // PERCENTAGE, FIXED_AMOUNT

  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal value;          // 10 = 10% hoặc 50000đ

  @Column(name = "min_order_amount", precision = 18, scale = 2)
  private BigDecimal minOrderAmount; // Đơn tối thiểu

  @Column(name = "max_discount", precision = 18, scale = 2)
  private BigDecimal maxDiscount;    // Giảm tối đa (cho PERCENTAGE)

  @Column(name = "usage_limit")
  private Integer usageLimit;        // null = không giới hạn

  @Column(name = "used_count", nullable = false)
  private int usedCount = 0;

  @Column(name = "start_date")
  private LocalDateTime startDate;

  @Column(name = "end_date")
  private LocalDateTime endDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private VoucherStatus status = VoucherStatus.ACTIVE;

  public enum VoucherType   { PERCENTAGE, FIXED_AMOUNT }
  public enum VoucherStatus { ACTIVE, INACTIVE, EXPIRED }

  public boolean isValid() {
    LocalDateTime now = LocalDateTime.now();
    return status == VoucherStatus.ACTIVE
      && (startDate == null || now.isAfter(startDate))
      && (endDate   == null || now.isBefore(endDate))
      && (usageLimit == null || usedCount < usageLimit);
  }
}