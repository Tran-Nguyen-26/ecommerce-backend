package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.catalog.domain.Product;
import com.ttn.ecommerce.modules.catalog.domain.ProductImage;
import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.user.application.port.CatalogPort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WishlistCatalogPortImpl implements CatalogPort {

  private final ProductJpaRepository     productRepository;
  private final ProductVariantJpaRepository variantRepository;

  @Override
  public ProductSnapshot getProduct(UUID productId) {
    Product product = productRepository
      .findById(productId)
      .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    
    //check soft delete
    if (product.getDeletedAt() != null) {
      throw new BusinessException(
        ErrorCode.PRODUCT_NOT_FOUND,
        "Sản phẩm không còn tồn tại");
    }

    // Lấy giá thấp nhất từ variants
    BigDecimal minPrice = variantRepository
      .findAllByProductIdAndStatus(
          productId,
          ProductVariant.VariantStatus.ACTIVE)
      .stream()
      .map(ProductVariant::getPrice)
      .min(BigDecimal::compareTo)
      .orElse(BigDecimal.ZERO);

    // Lấy ảnh đầu tiên
    String imageUrl = product.getImages().stream()
      .findFirst()
      .map(ProductImage::getUrl)
      .orElse(null);

    return new ProductSnapshot(
      product.getId(),
      product.getName(),
      product.getSlug(),
      imageUrl,
      minPrice
    );
  }
}