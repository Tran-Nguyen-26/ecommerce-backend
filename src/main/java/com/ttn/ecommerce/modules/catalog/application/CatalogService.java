package com.ttn.ecommerce.modules.catalog.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.catalog.infrastructure.CategoryJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductVariantJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;
import com.ttn.ecommerce.modules.catalog.application.dto.CategoryRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.CategoryResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.ProductRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.ProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.VariantRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.VariantResponse;
import com.ttn.ecommerce.modules.catalog.domain.Category;
import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogService {

  private final CategoryJpaRepository     categoryRepository;
  private final ProductJpaRepository      productRepository;
  private final ProductVariantJpaRepository variantRepository;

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

  public CategoryResponse createCategory(CategoryRequest request) {
    if (categoryRepository.existsBySlug(request.slug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    Category category = new Category();
    category.setName(request.name());
    category.setSlug(request.slug());
    category.setImageUrl(request.imageUrl());
    category.setSortOrder(request.sortOrder());

    // Nếu có parentId thì set category cha
    if (request.parentId() != null) {
      Category parent = categoryRepository.findById(request.parentId())
        .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
      category.setParent(parent);
    }

    return CategoryResponse.from(categoryRepository.save(category));
  }

  public void deleteCategory(UUID id) {
    Category category = categoryRepository.findById(id)
      .orElseThrow(() -> new BusinessException(
        ErrorCode.CATEGORY_NOT_FOUND));
    category.setStatus(Category.CategoryStatus.INACTIVE);
    categoryRepository.save(category);
  }

  public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
    Category category = categoryRepository.findById(id)
      .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

    if (!category.getSlug().equals(request.slug())
        && categoryRepository.existsBySlug(request.slug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    category.setName(request.name());
    category.setSlug(request.slug());
    category.setImageUrl(request.imageUrl());
    category.setSortOrder(request.sortOrder());

    return CategoryResponse.from(categoryRepository.save(category));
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

  // ── Products — Admin ──────────────────────────────────

  public ProductResponse createProduct(ProductRequest request) {
    if (productRepository.existsBySlug(request.slug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    Category category = categoryRepository.findById(request.categoryId())
      .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

    Product product = new Product();
    product.setName(request.name());
    product.setSlug(request.slug());
    product.setDescription(request.description());
    product.setCategory(category);

    if (request.status() != null) {
      product.setStatus(Product.ProductStatus.valueOf(request.status()));
    }

    return ProductResponse.from(productRepository.save(product));
  }

  public ProductResponse updateProduct(UUID id, ProductRequest request) {
    Product product = productRepository.findById(id)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

    // Kiểm tra slug trùng (trừ chính nó)
    if (!product.getSlug().equals(request.slug())
          && productRepository.existsBySlug(request.slug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    Category category = categoryRepository.findById(request.categoryId())
      .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

    product.setName(request.name());
    product.setSlug(request.slug());
    product.setDescription(request.description());
    product.setCategory(category);

    if (request.status() != null) {
      product.setStatus(Product.ProductStatus.valueOf(request.status()));
    }

    return ProductResponse.from(productRepository.save(product));
  }

  public VariantResponse addVariant(UUID productId, VariantRequest request) {
    if (variantRepository.existsBySku(request.sku())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    Product product = productRepository.findById(productId)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

    ProductVariant variant = new ProductVariant();
    variant.setProduct(product);
    variant.setSku(request.sku());
    variant.setName(request.name());
    variant.setAttributes(request.attributes());
    variant.setPrice(request.price());
    variant.setOriginalPrice(request.originalPrice());
    variant.setImageUrl(request.imageUrl());

    return VariantResponse.from(variantRepository.save(variant));
  }

  public void deleteProduct(UUID id) {
    Product product = productRepository.findById(id)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    product.setDeletedAt(LocalDateTime.now());
    productRepository.save(product);  // soft delete
  }
}