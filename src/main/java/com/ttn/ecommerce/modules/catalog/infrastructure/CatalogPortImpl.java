package com.ttn.ecommerce.modules.catalog.infrastructure;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.catalog.domain.ProductVariant;
import com.ttn.ecommerce.modules.order.application.port.CatalogPort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CatalogPortImpl implements CatalogPort {

  private final ProductVariantJpaRepository variantRepository;

  @Override
  public VariantSnapshot getVariantBySku(String sku) {
    ProductVariant variant = variantRepository.findBySku(sku)
      .orElseThrow(() -> new BusinessException(ErrorCode.VARIANT_NOT_FOUND));

    return new VariantSnapshot(
      variant.getSku(),
      variant.getProduct().getId(),
      variant.getProduct().getName(),
      variant.getName(),
      variant.getImageUrl(),
      variant.getPrice()
    );
  }
}