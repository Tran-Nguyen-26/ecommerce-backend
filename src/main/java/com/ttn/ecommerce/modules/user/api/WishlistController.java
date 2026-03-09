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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Danh mục sản phẩm yêu thích")
public class WishlistController {

  private final WishlistService wishlistService;

  @Operation(summary = "Danh sách sản phẩm yêu thích")
  @GetMapping
  public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getWishlist(Authentication auth) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
        wishlistService.getWishlist(userId)));
  }

  @Operation(summary = "Thêm, xóa sản phẩm yêu thích")
  @PostMapping("/{productId}")
  public ResponseEntity<ApiResponse<Map<String,Object>>>
          toggle(Authentication auth,
                  @PathVariable UUID productId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
      wishlistService.toggleWishlist(userId, productId)));
  }

  @Operation(summary = "Kiểm tra sản phẩm có trong danh sách yêu thích")
  @GetMapping("/{productId}/check")
  public ResponseEntity<ApiResponse<Map<String,Boolean>>>
          check(Authentication auth,
                @PathVariable UUID productId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
        wishlistService.checkWishlist(userId, productId)));
  }

  @Operation(summary = "Xóa sản phẩm khỏi danh sách yêu thích")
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