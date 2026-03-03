package com.ttn.ecommerce.modules.inventory.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.inventory.domain.StockTransaction;

@Repository
public interface StockTransactionJpaRepository extends JpaRepository<StockTransaction, UUID> {

  List<StockTransaction> findAllBySkuOrderByCreatedAtDesc(String sku);
}