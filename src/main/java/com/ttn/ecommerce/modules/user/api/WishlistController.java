package com.ttn.ecommerce.modules.user.api;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.user.application.WishlistService;
import com.ttn.ecommerce.modules.user.application.dto.response.WishlistItemResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

  private final WishlistService wishlistService;

  @GetMapping
  public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getWishlist(Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
        wishlistService.getWishlist(userId)));
  }

  @PostMapping("/{productId}")
  public ResponseEntity<ApiResponse<Map<String, Object>>>
          toggle(Authentication auth,
                  @PathVariable UUID productId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
      wishlistService.toggleWishlist(userId, productId)));
  }

  @GetMapping("/{productId}/check")
  public ResponseEntity<ApiResponse<Map<String, Boolean>>>
          check(Authentication auth,
                @PathVariable UUID productId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
        wishlistService.checkWishlist(userId, productId)));
  }

  @DeleteMapping("/{productId}")
  public ResponseEntity<ApiResponse<Void>>
          remove(Authentication auth,
                  @PathVariable UUID productId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    wishlistService.removeFromWishlist(userId, productId);
    return ResponseEntity.ok(
        ApiResponse.ok("Đã xóa khỏi yêu thích"));
  }
}