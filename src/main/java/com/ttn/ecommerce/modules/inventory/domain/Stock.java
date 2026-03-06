package com.ttn.ecommerce.modules.inventory.domain;

import java.time.LocalDateTime;

import com.ttn.ecommerce.shared.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
  name = "stock",
  indexes = {
    @Index(name = "idx_stock_sku", columnList = "sku", unique = true)
  }
)
@Getter @Setter
@NoArgsConstructor
public class Stock extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String sku;

  @Column(nullable = false)
  private int quantity = 0;

  @Column(name = "reserved_quantity", nullable = false)
  private int reservedQuantity = 0;

  @Version
  private int version;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  // Helper — số lượng thực tế có thể bán
  public int getAvailable() {
    return quantity - reservedQuantity;
  }

  // Helper — kiểm tra đủ hàng
  public boolean isAvailable(int requested) {
    return getAvailable() >= requested;
  }
}