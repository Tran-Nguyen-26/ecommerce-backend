package com.ttn.ecommerce.modules.inventory.infrastructure;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.inventory.application.InventoryService;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.modules.order.application.port.InventoryPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryPortImpl implements InventoryPort {

  private final InventoryService inventoryService;

  @Override
  public void checkAvailable(String sku, int quantity) {
    inventoryService.checkAvailable(sku, quantity);
  }

  @Override
  public void reserve(String sku, int quantity, UUID orderId) {
    inventoryService.reserveStock(sku, quantity, orderId);
  }

  @Override
  public void release(String sku, int quantity, UUID orderId) {
    inventoryService.releaseStock(sku, quantity, orderId);
  }

  @Override
  public void commit(String sku, int quantity, UUID orderId) {
    inventoryService.commitStock(sku, quantity, orderId);
  }

  @Override
  public StockCheckResponse checkStock(String sku) {
    return inventoryService.checkStock(sku);
  }
}