package com.ttn.ecommerce.modules.inventory.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.inventory.domain.Stock;

@Repository
public interface StockJpaRepository extends JpaRepository<Stock, UUID> {

  Optional<Stock> findBySku(String sku);
  boolean existsBySku(String sku);
  List<Stock> findAllBySkuIn(List<String> skus);
}