package com.ttn.ecommerce.modules.user.application;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.user.application.dto.response.WishlistItemResponse;
import com.ttn.ecommerce.modules.user.application.port.CatalogPort;
import com.ttn.ecommerce.modules.user.domain.WishlistItem;
import com.ttn.ecommerce.modules.user.infrastructure.WishlistJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class WishlistService {

  private final WishlistJpaRepository wishlistRepository;
  private final CatalogPort           catalogPort;

  // ── Thêm vào wishlist ─────────────────────────────
  public WishlistItemResponse addToWishlist(UUID userId, UUID productId) {

    // Check đã thích chưa
    if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
      throw new BusinessException(
        ErrorCode.WISHLIST_ALREADY_EXISTS,
        "Sản phẩm đã có trong danh sách yêu thích");
    }

    // Check product tồn tại
    CatalogPort.ProductSnapshot product = catalogPort.getProduct(productId);

    WishlistItem item = new WishlistItem();
    item.setUserId(userId);
    item.setProductId(productId);

    WishlistItem saved = wishlistRepository.save(item);

    log.info("Added to wishlist: user={} product={}",
        userId, productId);

    return toResponse(saved, product);
  }

  // ── Xóa khỏi wishlist ─────────────────────────────
  public void removeFromWishlist(UUID userId, UUID productId) {

    if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
      throw new BusinessException(
        ErrorCode.WISHLIST_NOT_FOUND,
        "Sản phẩm không có trong danh sách yêu thích");
    }

    wishlistRepository.deleteByUserIdAndProductId(userId, productId);

    log.info("Removed from wishlist: user={} product={}",
      userId, productId);
  }

  // ── Toggle — thêm nếu chưa có, xóa nếu đã có ─────
  public Map<String, Object> toggleWishlist(UUID userId, UUID productId) {

    boolean exists = wishlistRepository
      .existsByUserIdAndProductId(userId, productId);

    if (exists) {
      wishlistRepository.deleteByUserIdAndProductId(userId, productId);
      return Map.of(
        "liked", false, "message", "Đã xóa khỏi yêu thích");
    } else {
      catalogPort.getProduct(productId); // validate
      WishlistItem item = new WishlistItem();
      item.setUserId(userId);
      item.setProductId(productId);
      wishlistRepository.save(item);
      return Map.of(
        "liked", true, "message", "Đã thêm vào yêu thích");
    }
  }

  // ── Xem danh sách wishlist ────────────────────────
  @Transactional(readOnly = true)
  public List<WishlistItemResponse> getWishlist(UUID userId) {

    return wishlistRepository
      .findAllByUserId(userId)
      .stream()
      .map(item -> {
        try {
          CatalogPort.ProductSnapshot product =
            catalogPort.getProduct(item.getProductId());
          return toResponse(item, product);
        } catch (BusinessException e) {
            // Product bị xóa → bỏ qua
            return null;
        }
      })
      .filter(Objects::nonNull)
      .toList();
  }

  // ── Check đã thích chưa ───────────────────────────
  @Transactional(readOnly = true)
  public Map<String, Boolean> checkWishlist(UUID userId, UUID productId) {
    boolean liked = wishlistRepository.existsByUserIdAndProductId(userId, productId);
    return Map.of("liked", liked);
  }

  // ── Helper ────────────────────────────────────────
  private WishlistItemResponse toResponse(WishlistItem item, CatalogPort.ProductSnapshot product) {
    return new WishlistItemResponse(
      item.getId(),
      product.productId(),
      product.name(),
      product.slug(),
      product.imageUrl(),
      product.minPrice(),
      0.0,        //? thêm sau 
      item.getCreatedAt()
    );
  }
}