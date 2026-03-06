package com.ttn.ecommerce.modules.inventory.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "stock_transactions",
  indexes = {
    @Index(name = "idx_stock_tx_sku",
            columnList = "sku"),
    @Index(name = "idx_stock_tx_sku_created_at",
            columnList = "sku, created_at") // getTransactions()
  }
)
@Getter @Setter
@NoArgsConstructor
public class StockTransaction extends BaseEntity {

  @Column(nullable = false)
  private String sku;

  @Column(nullable = false)
  private int delta;          // dương = tăng, âm = giảm

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionType type;

  @Column(name = "reference_id")
  private UUID referenceId;   // orderId hoặc importId

  private String note;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();

  public enum TransactionType {
    IMPORT,   // admin nhập hàng
    RESERVE,  // giữ hàng khi đặt đơn
    RELEASE,  // hoàn lại khi đơn thất bại/hủy
    COMMIT,   // trừ hàng khi thanh toán thành công
    ADJUST,   // admin điều chỉnh thủ công
    RESTORE   // phục hồi lại quantity khi đơn đã commit nhưng bị hủy/hoàn trả
  }
}