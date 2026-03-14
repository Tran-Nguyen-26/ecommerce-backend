package com.ttn.ecommerce.modules.review.api;

import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.infrastructure.security.AuthUtils;
import com.ttn.ecommerce.modules.review.application.ReviewService;
import com.ttn.ecommerce.modules.review.application.dto.request.ReviewRequest;
import com.ttn.ecommerce.modules.review.application.dto.response.ProductRatingResponse;
import com.ttn.ecommerce.modules.review.application.dto.response.ReviewResponse;
import com.ttn.ecommerce.shared.response.ApiResponse;
import com.ttn.ecommerce.shared.response.PageResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Reviews")
public class ReviewController {

  private final ReviewService reviewService;

  // Customer viết review
  @Operation(summary = "Người dùng thêm review cho sản phẩm")
  @PostMapping("/products/{productId}/reviews")
  public ResponseEntity<ApiResponse<ReviewResponse>> create(
          Authentication auth,
          @PathVariable UUID productId,
          @Valid @RequestBody ReviewRequest request) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(ApiResponse.ok(
        reviewService.createReview(userId, productId, request),
        "Cảm ơn bạn đã đánh giá!"));
  }

  // Public: xem review của product
  @Operation(summary = "Xem review của sản phẩm")
  @GetMapping("/products/{productId}/reviews")
  public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getReviews(
          @PathVariable UUID productId,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "10") int size,
          @RequestParam(defaultValue = "createdAt,desc")
              String sort) {
    String[] s = sort.split(",");
    Pageable pageable = PageRequest.of(page, size,
      Sort.by(Sort.Direction.fromString(s[1]), s[0]));
    return ResponseEntity.ok(ApiResponse.ok(
      PageResponse.from(reviewService.getProductReviews(productId, pageable))));
  }

  // Public: rating summary
  @Operation(summary = "Xem rating của sản phẩm")
  @GetMapping("/products/{productId}/rating")
  public ResponseEntity<ApiResponse<ProductRatingResponse>> getRating(
          @PathVariable UUID productId) {
    return ResponseEntity.ok(ApiResponse.ok(
      reviewService.getProductRating(productId)));
  }

  // Customer xóa review của mình
  @Operation(summary = "Người dùng xóa review của mình")
  @DeleteMapping("/reviews/{reviewId}")
  public ResponseEntity<ApiResponse<Void>> delete(
          Authentication auth,
          @PathVariable UUID reviewId) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    reviewService.deleteReview(reviewId, userId);
    return ResponseEntity.ok(
      ApiResponse.ok("Đã xóa đánh giá"));
  }

  // Customer xem review của mình
  @Operation(summary = "Người dùng xem tất cả review của mình")
  @GetMapping("/users/me/reviews")
  public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getMyReviews(
          Authentication auth,
          @RequestParam(defaultValue = "0")  int page,
          @RequestParam(defaultValue = "10") int size) {
    UUID userId = AuthUtils.getCurrentUserId(auth);
    return ResponseEntity.ok(ApiResponse.ok(
      PageResponse.from(reviewService.getMyReviews(userId, PageRequest.of(page, size)))));
  }
}