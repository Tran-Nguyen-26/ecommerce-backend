package com.ttn.ecommerce.modules.order.application;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.order.application.dto.request.VoucherRequest;
import com.ttn.ecommerce.modules.order.application.dto.response.VoucherResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.VoucherValidateResponse;
import com.ttn.ecommerce.modules.order.domain.Voucher;
import com.ttn.ecommerce.modules.order.infrastructure.VoucherJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

// application/VoucherService.java
@Service
@RequiredArgsConstructor
@Transactional
public class VoucherService {

  private final VoucherJpaRepository voucherRepository;

  // ── Tính discount ─────────────────────────────────────
  public BigDecimal calculateDiscount(String code, BigDecimal subtotal) {
      if (code == null || code.isBlank()) return BigDecimal.ZERO;

      Voucher voucher = voucherRepository
          .findByCodeAndStatus(code, Voucher.VoucherStatus.ACTIVE)
          .orElseThrow(() -> new BusinessException(
              ErrorCode.VOUCHER_NOT_FOUND));

      if (!voucher.isValid()) {
          throw new BusinessException(ErrorCode.VOUCHER_EXPIRED);
      }

      // Kiểm tra đơn tối thiểu
      if (voucher.getMinOrderAmount() != null
              && subtotal.compareTo(voucher.getMinOrderAmount()) < 0) {
          throw new BusinessException(ErrorCode.VOUCHER_MIN_ORDER,
              String.format("Đơn tối thiểu %.0fđ để dùng voucher này",
                  voucher.getMinOrderAmount().doubleValue()));
      }

      BigDecimal discount;

      if (voucher.getType() == Voucher.VoucherType.PERCENTAGE) {
          // Giảm theo %
          discount = subtotal
              .multiply(voucher.getValue())
              .divide(BigDecimal.valueOf(100), 0,
                  java.math.RoundingMode.FLOOR);

          // Giới hạn giảm tối đa
          if (voucher.getMaxDiscount() != null) {
              discount = discount.min(voucher.getMaxDiscount());
          }
      } else {
          // Giảm cố định
          discount = voucher.getValue().min(subtotal);
      }

      return discount;
  }

  // ── Increment usedCount sau khi đặt hàng ─────────────
  public void useVoucher(String code) {
      if (code == null || code.isBlank()) return;

      voucherRepository.findByCodeAndStatus(
              code, Voucher.VoucherStatus.ACTIVE)
          .ifPresent(voucher -> {
              voucher.setUsedCount(voucher.getUsedCount() + 1);
              // Nếu đã dùng hết limit → đánh dấu INACTIVE
              if (voucher.getUsageLimit() != null
                      && voucher.getUsedCount() >=
                          voucher.getUsageLimit()) {
                  voucher.setStatus(Voucher.VoucherStatus.INACTIVE);
              }
              voucherRepository.save(voucher);
          });
  }

  // ── Admin CRUD ────────────────────────────────────────
  public VoucherResponse create(VoucherRequest request) {
      if (voucherRepository.existsByCode(request.code())) {
          throw new BusinessException(ErrorCode.VOUCHER_ALREADY_EXISTS);
      }
      Voucher voucher = new Voucher();
      mapToEntity(voucher, request);
      return VoucherResponse.from(voucherRepository.save(voucher));
  }

  public VoucherResponse update(UUID id, VoucherRequest request) {
      Voucher voucher = voucherRepository.findById(id)
          .orElseThrow(() -> new BusinessException(
              ErrorCode.VOUCHER_NOT_FOUND));
      mapToEntity(voucher, request);
      return VoucherResponse.from(voucherRepository.save(voucher));
  }

  public void delete(UUID id) {
      Voucher voucher = voucherRepository.findById(id)
          .orElseThrow(() -> new BusinessException(
              ErrorCode.VOUCHER_NOT_FOUND));
      voucher.setStatus(Voucher.VoucherStatus.INACTIVE);
      voucherRepository.save(voucher);
  }

  @Transactional(readOnly = true)
  public Page<VoucherResponse> getAll(Pageable pageable) {
      return voucherRepository.findAll(pageable)
          .map(VoucherResponse::from);
  }

  // ── Validate voucher trước khi đặt ───────────────────
  @Transactional(readOnly = true)
  public VoucherValidateResponse validate(String code,
                                            BigDecimal subtotal) {
      try {
          BigDecimal discount = calculateDiscount(code, subtotal);
          return new VoucherValidateResponse(
              true, discount, "Voucher hợp lệ");
      } catch (BusinessException e) {
          return new VoucherValidateResponse(
              false, BigDecimal.ZERO, e.getMessage());
      }
  }

  private void mapToEntity(Voucher v, VoucherRequest r) {
    v.setCode(r.code().toUpperCase());
    v.setType(r.type());
    v.setValue(r.value());
    v.setMinOrderAmount(r.minOrderAmount());
    v.setMaxDiscount(r.maxDiscount());
    v.setUsageLimit(r.usageLimit());
    v.setStartDate(r.startDate());
    v.setEndDate(r.endDate());
  }
}