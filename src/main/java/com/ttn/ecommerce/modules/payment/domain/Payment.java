package com.ttn.ecommerce.modules.payment.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
  name = "payments",
  indexes = {
    @Index(name = "idx_payments_order_id",
            columnList = "order_id",
            unique = true),
    @Index(name = "idx_payments_status", columnList = "status")
  }
)
@Getter @Setter
@NoArgsConstructor
public class Payment extends BaseEntity {

  @Column(name = "order_id", nullable = false, unique = true)
  private UUID orderId;

  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PaymentMethod method;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PaymentStatus status = PaymentStatus.PENDING;

  @Column(name = "provider_tx_id")
  private String providerTxId;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "provider_response", columnDefinition = "jsonb")
  private String providerResponse;

  @Column(name = "paid_at")
  private LocalDateTime paidAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @OneToMany(mappedBy = "payment",
              cascade = CascadeType.ALL,
              fetch = FetchType.LAZY)
  @OrderBy("createdAt ASC")
  private List<PaymentEvent> events = new ArrayList<>();

  public enum PaymentMethod { COD, VNPAY, MOMO }

  public enum PaymentStatus { PENDING, COMPLETED, FAILED, REFUNDED }
}