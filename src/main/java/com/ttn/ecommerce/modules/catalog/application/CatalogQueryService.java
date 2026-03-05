package com.ttn.ecommerce.modules.catalog.application;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.catalog.domain.Category;
import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.catalog.infrastructure.CategoryJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductJpaRepository;
import com.ttn.ecommerce.modules.inventory.application.dto.response.StockCheckResponse;
import com.ttn.ecommerce.modules.inventory.infrastructure.InventoryPortImpl;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogQueryService {

  private final ProductJpaRepository  productRepository;
  private final CategoryJpaRepository categoryRepository;
  private final InventoryPortImpl inventoryPortImpl;

   // ── Categories ────────────────────────────────────────

  @Transactional(readOnly = true)
  public List<CategoryResponse> getAllCategories() {
    // Chỉ lấy root categories — children được load đệ quy
    return categoryRepository
      .findAllByParentIsNullAndStatus(Category.CategoryStatus.ACTIVE)
      .stream()
      .map(CategoryResponse::from)
      .toList();
  }

    // ── Products — Public ─────────────────────────────────
  
  @Transactional(readOnly = true)
  public Page<ProductResponse> getProducts(UUID categoryId, String search, Pageable pageable) {

    Page<Product> page;

    if (search != null && !search.isBlank()) {
      page = productRepository
        .findAllByNameContainingIgnoreCaseAndStatusAndDeletedAtIsNull(
          search, Product.ProductStatus.ACTIVE, pageable);
    } else if (categoryId != null) {
      page = productRepository
        .findAllByCategoryIdAndStatusAndDeletedAtIsNull(
          categoryId, Product.ProductStatus.ACTIVE, pageable);
    } else {
      page = productRepository
        .findAllByStatusAndDeletedAtIsNull(
          Product.ProductStatus.ACTIVE, pageable);
    }

    return page.map(ProductResponse::from);
  }

  @Transactional(readOnly = true)
  public ProductResponse getProductBySlug(String slug) {
    Product product = productRepository
      .findBySlugAndDeletedAtIsNull(slug)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    return ProductResponse.from(product);
  }

  // CatalogService.java
  @Transactional(readOnly = true)
  public List<StockCheckResponse> getStockBySlug(String slug) {
    Product product = productRepository
      .findBySlugAndDeletedAtIsNull(slug)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

    return product.getVariants().stream()
      .filter(v -> v.getStatus() == ProductVariant.VariantStatus.ACTIVE)
      .map(variant -> inventoryPortImpl.checkStock(variant.getSku()))
      .toList();
  }
}