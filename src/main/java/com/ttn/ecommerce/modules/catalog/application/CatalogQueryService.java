package com.ttn.ecommerce.modules.catalog.application;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.ttn.ecommerce.modules.catalog.application.dto.request.ProductSearchRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.catalog.domain.Category;
import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.catalog.infrastructure.CategoryJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductSpecification;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.modules.inventory.infrastructure.InventoryPortImpl;
import com.ttn.ecommerce.shared.cache.CacheKeyGenerator;
import com.ttn.ecommerce.shared.cache.CachePort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogQueryService {

  private final ProductJpaRepository  productRepository;
  private final CategoryJpaRepository categoryRepository;
  private final InventoryPortImpl inventoryPortImpl;
  private final CachePort cachePort;

  @Value("${app.cache.categories-ttl-minutes:30}")
    private int categoriesTtl;

  @Value("${app.cache.product-ttl-minutes:10}")
  private int productTtl;

  @Value("${app.cache.stock-ttl-seconds:30}")
  private int stockTtl; 

   // ── Categories ────────────────────────────────────────
  @Transactional(readOnly = true)
  public List<CategoryResponse> getAllCategories() {
    String key = CacheKeyGenerator.categories();

    return cachePort.get(key, new TypeReference<List<CategoryResponse>>() {})
      .orElseGet(() -> {
        List<CategoryResponse> result =
          categoryRepository
            .findAllByParentIsNullAndStatus(Category.CategoryStatus.ACTIVE)
            .stream()
            .map(CategoryResponse::from)
            .toList();

        cachePort.put(key, result, Duration.ofMinutes(categoriesTtl));

        return result;
      });
  }
    // ── Products — Public ─────────────────────────────────
  
  @Transactional(readOnly = true)
  public Page<ProductResponse> getProducts(ProductSearchRequest request, Pageable pageable) {

    Specification<Product> spec = ProductSpecification.build(request);

    return productRepository
      .findAll(spec, pageable)
      .map(ProductResponse::from);
  }

  @Transactional(readOnly = true)
  public ProductResponse getProductBySlug(String slug) {
    String key = CacheKeyGenerator.product(slug);

    return cachePort.get(key, new TypeReference<ProductResponse>() {})
      .orElseGet(() -> {
        Product product = productRepository
          .findBySlugAndDeletedAtIsNull(slug)
          .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        ProductResponse response = ProductResponse.from(product);

        cachePort.put(key, response, Duration.ofMinutes(productTtl));

        return response;
      });
  }

  @Transactional(readOnly = true)
  public List<StockCheckResponse> getStockBySlug(String slug) {
    Product product = productRepository
      .findBySlugAndDeletedAtIsNull(slug)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    
    String key = CacheKeyGenerator.stock(slug);

    return cachePort.get(key, new TypeReference<List<StockCheckResponse>>() {})
      .orElseGet(() -> {
        List<StockCheckResponse> result = product
          .getVariants().stream()
          .filter(v -> v.getStatus() == ProductVariant.VariantStatus.ACTIVE)
          .map(v -> inventoryPortImpl.checkStock(v.getSku()))
          .toList();

        cachePort.put(key, result, Duration.ofSeconds(stockTtl));

        return result;
      });
  }
}