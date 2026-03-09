package com.ttn.ecommerce.modules.catalog.application;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.catalog.application.dto.request.ProductRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.request.VariantRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.ProductResponse;
import com.ttn.ecommerce.modules.catalog.application.dto.response.VariantResponse;
import com.ttn.ecommerce.modules.catalog.domain.Category;
import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.catalog.infrastructure.CategoryJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductImageJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductJpaRepository;
import com.ttn.ecommerce.modules.catalog.infrastructure.ProductVariantJpaRepository;
import com.ttn.ecommerce.shared.cache.CacheKeyGenerator;
import com.ttn.ecommerce.shared.cache.CachePort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;
import com.ttn.ecommerce.shared.storage.CloudinaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductJpaRepository        productRepository;
    private final ProductVariantJpaRepository variantRepository;
    private final ProductImageJpaRepository   imageRepository;
    private final CategoryJpaRepository       categoryRepository;
    private final CloudinaryService           cloudinaryService;
    private final CachePort                   cachePort;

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

    // xóa cache product + recommended
    cachePort.evictByPattern("catalog:products:*");
    cachePort.evict(CacheKeyGenerator.recommended());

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

    Product saved = productRepository.save(product);

    // xóa cache product + related + recommended
    cachePort.evict(CacheKeyGenerator.product(saved.getSlug()));
    cachePort.evict(CacheKeyGenerator.related(saved.getSlug()));
    cachePort.evictByPattern("catalog:products:*");
    cachePort.evict(CacheKeyGenerator.recommended());

    return ProductResponse.from(saved);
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

    // Xóa tất cả ảnh của product trên Cloudinary
    product.getImages().forEach(image ->
      cloudinaryService.delete(image.getUrl()));

    // Xóa ảnh của từng variant nếu có
    product.getVariants().forEach(variant -> {
      if (variant.getImageUrl() != null) {
        cloudinaryService.delete(variant.getImageUrl());
      }
    });

    product.setDeletedAt(LocalDateTime.now());
    productRepository.save(product);  // soft delete

    //xóa cache
    cachePort.evict(CacheKeyGenerator.product(product.getSlug()));
    cachePort.evict(CacheKeyGenerator.related(product.getSlug()));
    cachePort.evictByPattern("catalog:products:*");
    cachePort.evict(CacheKeyGenerator.recommended());
  }
}