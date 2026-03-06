package com.ttn.ecommerce.modules.order.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "orders",
  indexes = {
    @Index(name = "idx_orders_user_id", columnList = "user_id"),
    @Index(name = "idx_orders_status", columnList = "status"),
    @Index(name = "idx_orders_created_at", columnList = "created_at"),
    @Index(name = "idx_orders_user_id_status", columnList = "user_id, status"),  // composite
    @Index(name = "idx_orders_status_created_at", columnList = "status, created_at") // timeout job
  }
)
@Getter @Setter
@NoArgsConstructor
public class Order extends BaseEntity {

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status = OrderStatus.PENDING_PAYMENT;

  // ── Snapshot địa chỉ giao hàng ────────────────────────
  @Column(name = "shipping_name", nullable = false)
  private String shippingName;

  @Column(name = "shipping_phone", nullable = false)
  private String shippingPhone;

  @Column(name = "shipping_address", nullable = false)
  private String shippingAddress;

  // ── Tiền ──────────────────────────────────────────────
  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal subtotal;

  @Column(name = "shipping_fee", nullable = false,
          precision = 18, scale = 2)
  private BigDecimal shippingFee = BigDecimal.ZERO;

  @Column(name = "discount_amount", nullable = false,
          precision = 18, scale = 2)
  private BigDecimal discountAmount = BigDecimal.ZERO;

  @Column(name = "total_amount", nullable = false,
          precision = 18, scale = 2)
  private BigDecimal totalAmount;

  @Column(name = "voucher_code")
  private String voucherCode;

  private String note;

  @OneToMany(mappedBy = "order",
              cascade = CascadeType.ALL,
              orphanRemoval = true,
              fetch = FetchType.LAZY)
  private List<OrderItem> items = new ArrayList<>();

  @OneToMany(mappedBy = "order",
              cascade = CascadeType.ALL,
              fetch = FetchType.LAZY)
  @OrderBy("createdAt ASC")
  private List<OrderStatusHistory> statusHistories = new ArrayList<>();

  public enum OrderStatus {
    PENDING_PAYMENT, CONFIRMED,
    SHIPPING, DELIVERED, CANCELLED
  }
}