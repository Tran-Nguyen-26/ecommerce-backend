package com.ttn.ecommerce.modules.order.application.port;

import java.util.UUID;

import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;

public interface InventoryPort {

    // Kiểm tra SKU có đủ hàng không.
    void checkAvailable(String sku, int quantity);

    // Giữ hàng sau khi đặt đơn thành công.
    void reserve(String sku, int quantity, UUID orderId);

    // Hoàn hàng đã giữ khi đơn bị hủy trước thanh toán.
    void release(String sku, int quantity, UUID orderId);

    // Trừ hàng thật khi thanh toán thành công.
    void commit(String sku, int quantity, UUID orderId);

    StockCheckResponse checkStock(String sku);
}