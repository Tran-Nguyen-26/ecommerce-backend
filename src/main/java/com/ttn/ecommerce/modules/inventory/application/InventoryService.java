package com.ttn.ecommerce.modules.inventory.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockTransactionResponse;
import com.ttn.ecommerce.modules.inventory.application.dto.request.StockUpdateRequest;
import com.ttn.ecommerce.modules.inventory.domain.Stock;
import com.ttn.ecommerce.modules.inventory.domain.StockTransaction;
import com.ttn.ecommerce.modules.inventory.infrastructure.StockJpaRepository;
import com.ttn.ecommerce.modules.inventory.infrastructure.StockTransactionJpaRepository;
import com.ttn.ecommerce.shared.cache.CacheKeyGenerator;
import com.ttn.ecommerce.shared.cache.CachePort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;
import com.ttn.ecommerce.shared.retry.RetryOnOptimisticLock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InventoryService {

  private final StockJpaRepository            stockRepository;
  private final StockTransactionJpaRepository txRepository;
  private final CachePort                     cachePort;

  // ── Admin: Tạo stock cho SKU mới ─────────────────────
  public StockResponse createStock(String sku) {
    if (stockRepository.existsBySku(sku)) {
      return StockResponse.from(stockRepository.findBySku(sku).get());
    }
    Stock stock = new Stock();
    stock.setSku(sku);
    return StockResponse.from(stockRepository.save(stock));
  }

  // ── Admin: Cập nhật tồn kho (IMPORT / ADJUST) ────────
  public StockResponse updateStock(String sku, StockUpdateRequest request) {
    Stock stock = getStockBySku(sku);

    switch (request.type()) {
      case IMPORT -> stock.setQuantity(
        stock.getQuantity() + request.delta());

      case ADJUST -> {
        int newQty = stock.getQuantity() + request.delta();
        if (newQty < 0) throw new BusinessException(ErrorCode.OUT_OF_STOCK);
        stock.setQuantity(newQty);
      }
      default -> throw new BusinessException(ErrorCode.OUT_OF_STOCK);
    }

    stock.setUpdatedAt(LocalDateTime.now());
    stockRepository.save(stock);

    logTransaction(sku, request.delta(),request.type(), null, request.note());

    cachePort.evict(CacheKeyGenerator.stock(sku));

    return StockResponse.from(stock);
  }

  @Transactional(readOnly = true)
  public StockCheckResponse checkStock(String sku) {
    Stock stock = getStockBySku(sku);
    return new StockCheckResponse(
      sku,
      stock.getAvailable(),
      stock.getAvailable() > 0
    );
  }

  // ── Order: Kiểm tra đủ hàng ────────────────────
  @Transactional(readOnly = true)
  public void checkAvailable(String sku, int quantity) {
    Stock stock = getStockBySku(sku);
    if (!stock.isAvailable(quantity)) {
      throw new BusinessException(ErrorCode.OUT_OF_STOCK,
        String.format("SKU %s chỉ còn %d sản phẩm có thể bán", sku, stock.getAvailable()));
    }
  }

  // ── Order: Giữ hàng khi đặt đơn ──────────────────────
  @RetryOnOptimisticLock(maxRetries = 3, delayMs = 100)
  public void reserveStock(String sku, int quantity, UUID orderId) {
    Stock stock = getStockBySku(sku);

    if (!stock.isAvailable(quantity)) {
      throw new BusinessException(ErrorCode.OUT_OF_STOCK);
    }

    stock.setReservedQuantity(stock.getReservedQuantity() + quantity);
    stock.setUpdatedAt(LocalDateTime.now());
    stockRepository.save(stock);

    logTransaction(sku, quantity,
      StockTransaction.TransactionType.RESERVE, orderId, null);
    
    cachePort.evict(CacheKeyGenerator.stock(sku));
  }

  // ── Order: Hoàn hàng khi đơn thất bại/hủy ────────────
  public void releaseStock(String sku, int quantity, UUID orderId) {
    Stock stock = getStockBySku(sku);
    stock.setReservedQuantity(
      Math.max(0, stock.getReservedQuantity() - quantity));
    stock.setUpdatedAt(LocalDateTime.now());
    stockRepository.save(stock);

    logTransaction(sku, -quantity,
      StockTransaction.TransactionType.RELEASE, orderId, null);

    cachePort.evict(CacheKeyGenerator.stock(sku));
  }

    /**
   * Phục hồi lại số lượng hàng trong kho khi đơn hàng đã được commit (đã trừ quantity thật sự)
   * nhưng sau đó bị hủy hoặc hoàn trả.
   *
   * Nghiệp vụ:
   * - Tăng lại quantity (cộng thêm số lượng đã trừ).
   * - Ghi log giao dịch với TransactionType.RESTORE để audit.
   * - Dùng trong trường hợp đơn đã thanh toán thành công nhưng sau đó bị hủy/hoàn tiền.
   *
   * Khác biệt với releaseStock:
   * - releaseStock chỉ giảm reservedQuantity (hàng đang giữ).
   * - restoreStock cộng lại quantity (hàng đã trừ thật).
   */
  public void restoreStock(String sku, int quantity, UUID orderId) {
    Stock stock = getStockBySku(sku);
    stock.setQuantity(stock.getQuantity() + quantity);
    stock.setUpdatedAt(LocalDateTime.now());
    stockRepository.save(stock);

    logTransaction(sku, quantity,
      StockTransaction.TransactionType.RESTORE, orderId, null);
    
    cachePort.evict(CacheKeyGenerator.stock(sku));
  }


  // ── Order: Trừ hàng khi thanh toán thành công ─────────
  @RetryOnOptimisticLock(maxRetries = 3, delayMs = 100)
  public void commitStock(String sku, int quantity, UUID orderId) {
    Stock stock = getStockBySku(sku);
    stock.setQuantity(stock.getQuantity() - quantity);
    stock.setReservedQuantity(
      Math.max(0, stock.getReservedQuantity() - quantity));
    stock.setUpdatedAt(LocalDateTime.now());
    stockRepository.save(stock);

    logTransaction(sku, -quantity,
      StockTransaction.TransactionType.COMMIT, orderId, null);
    
    cachePort.evict(CacheKeyGenerator.stock(sku));
  }

  // ── Admin: Xem tồn kho ────────────────────────────────
  @Transactional(readOnly = true)
  public StockResponse getStock(String sku) {
    return StockResponse.from(getStockBySku(sku));
  }

  @Transactional(readOnly = true)
  public List<StockResponse> getAllStock() {
    return stockRepository.findAll().stream()
      .map(StockResponse::from)
      .toList();
  }

  // ── Admin: Xem lịch sử thay đổi ──────────────────────
  @Transactional(readOnly = true)
  public List<StockTransactionResponse> getTransactions(String sku) {
    return txRepository.findAllBySkuOrderByCreatedAtDesc(sku)
      .stream()
      .map(StockTransactionResponse::from)
      .toList();
  }

  // ── Helpers ───────────────────────────────────────────
  private Stock getStockBySku(String sku) {
    return stockRepository.findBySku(sku)
      .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NOT_FOUND));
  }

  private void logTransaction(String sku, int delta,
          StockTransaction.TransactionType type,
          UUID referenceId, String note) {
    StockTransaction tx = new StockTransaction();
    tx.setSku(sku);
    tx.setDelta(delta);
    tx.setType(type);
    tx.setReferenceId(referenceId);
    tx.setNote(note);
    txRepository.save(tx);
  }
}