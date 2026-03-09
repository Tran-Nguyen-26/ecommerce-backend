package com.ttn.ecommerce.modules.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ttn.ecommerce.modules.inventory.domain.Stock;
import com.ttn.ecommerce.modules.inventory.domain.StockTransaction;
import com.ttn.ecommerce.modules.inventory.infrastructure.StockJpaRepository;
import com.ttn.ecommerce.modules.inventory.infrastructure.StockTransactionJpaRepository;
import com.ttn.ecommerce.shared.cache.CachePort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService")
class InventoryServiceTest {

    @Mock StockJpaRepository            stockRepository;
    @Mock StockTransactionJpaRepository txRepository;
    @Mock CachePort                     cachePort;

    @InjectMocks InventoryService inventoryService;

    private static final String SKU      = "ATN-TRANG-L";
    private static final UUID   ORDER_ID = UUID.randomUUID();

    // ── Helper ────────────────────────────────────────
    private Stock buildStock(int quantity, int reserved) {
        Stock stock = new Stock();
        stock.setSku(SKU);
        stock.setQuantity(quantity);
        stock.setReservedQuantity(reserved);
        return stock;
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("checkAvailable()")
    class CheckAvailable {

        @Test
        @DisplayName("Đủ hàng → không throw")
        void sufficient_stock_no_exception() {
            Stock stock = buildStock(10, 2); // available = 8
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));

            assertThatNoException().isThrownBy(() ->
                inventoryService.checkAvailable(SKU, 5));
        }

        @Test
        @DisplayName("Không đủ hàng → throw OUT_OF_STOCK")
        void insufficient_stock_throws() {
            Stock stock = buildStock(5, 4); // available = 1
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));

            assertThatThrownBy(() ->
                inventoryService.checkAvailable(SKU, 3))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue(
                    "errorCode", ErrorCode.OUT_OF_STOCK);
        }

        @Test
        @DisplayName("SKU không tồn tại → throw SKU_NOT_FOUND")
        void sku_not_found_throws() {
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                inventoryService.checkAvailable(SKU, 1))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue(
                    "errorCode", ErrorCode.SKU_NOT_FOUND);
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("reserveStock()")
    class ReserveStock {

        @Test
        @DisplayName("Reserve thành công → tăng reservedQuantity")
        void reserve_success() {
            Stock stock = buildStock(10, 0);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            inventoryService.reserveStock(SKU, 3, ORDER_ID);

            assertThat(stock.getReservedQuantity())
                .isEqualTo(3);
            verify(stockRepository).save(stock);
            verify(txRepository).save(argThat(tx ->
                tx.getType() ==
                    StockTransaction.TransactionType.RESERVE
                && tx.getDelta() == 3));
            // Cache phải bị xóa
            verify(cachePort).evict(
                contains(SKU));
        }

        @Test
        @DisplayName("Reserve vượt available → throw OUT_OF_STOCK")
        void reserve_exceeds_available_throws() {
            Stock stock = buildStock(5, 3); // available = 2
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));

            assertThatThrownBy(() ->
                inventoryService.reserveStock(
                    SKU, 3, ORDER_ID))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue(
                    "errorCode", ErrorCode.OUT_OF_STOCK);

            verify(stockRepository, never()).save(any());
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("commitStock()")
    class CommitStock {

        @Test
        @DisplayName("Commit → giảm quantity và reservedQuantity")
        void commit_success() {
            Stock stock = buildStock(10, 3);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            inventoryService.commitStock(SKU, 3, ORDER_ID);

            assertThat(stock.getQuantity()).isEqualTo(7);
            assertThat(stock.getReservedQuantity())
                .isEqualTo(0);
            verify(txRepository).save(argThat(tx ->
                tx.getType() ==
                    StockTransaction.TransactionType.COMMIT
                && tx.getDelta() == -3));
            verify(cachePort).evict(contains(SKU));
        }

        @Test
        @DisplayName("reservedQuantity không âm sau commit")
        void reserved_quantity_not_negative() {
            // reserved < quantity commit
            Stock stock = buildStock(10, 1);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            inventoryService.commitStock(SKU, 3, ORDER_ID);

            // Math.max(0, 1-3) = 0
            assertThat(stock.getReservedQuantity())
                .isEqualTo(0);
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("releaseStock()")
    class ReleaseStock {

        @Test
        @DisplayName("Release → giảm reservedQuantity")
        void release_success() {
            Stock stock = buildStock(10, 5);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            inventoryService.releaseStock(SKU, 3, ORDER_ID);

            assertThat(stock.getReservedQuantity())
                .isEqualTo(2);
            verify(txRepository).save(argThat(tx ->
                tx.getType() ==
                    StockTransaction.TransactionType.RELEASE
                && tx.getDelta() == -3));
            verify(cachePort).evict(contains(SKU));
        }

        @Test
        @DisplayName("reservedQuantity không âm sau release")
        void reserved_quantity_not_negative() {
            Stock stock = buildStock(10, 1);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            // Release nhiều hơn reserved
            inventoryService.releaseStock(SKU, 5, ORDER_ID);

            // Math.max(0, 1-5) = 0
            assertThat(stock.getReservedQuantity())
                .isEqualTo(0);
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("restoreStock()")
    class RestoreStock {

        @Test
        @DisplayName("Restore → tăng lại quantity")
        void restore_success() {
            Stock stock = buildStock(7, 0);
            when(stockRepository.findBySku(SKU))
                .thenReturn(Optional.of(stock));
            when(stockRepository.save(any()))
                .thenReturn(stock);

            inventoryService.restoreStock(SKU, 3, ORDER_ID);

            assertThat(stock.getQuantity()).isEqualTo(10);
            verify(txRepository).save(argThat(tx ->
                tx.getType() ==
                    StockTransaction.TransactionType.RESTORE
                && tx.getDelta() == 3));
            verify(cachePort).evict(contains(SKU));
        }
    }
}