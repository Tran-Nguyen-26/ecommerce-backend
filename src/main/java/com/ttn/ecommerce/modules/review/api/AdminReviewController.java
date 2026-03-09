package com.ttn.ecommerce.modules.review.api;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ttn.ecommerce.modules.review.application.ReviewService;
import com.ttn.ecommerce.modules.review.application.dto.response.ReviewResponse;
import com.ttn.ecommerce.modules.review.domain.Review;
import com.ttn.ecommerce.shared.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Reviews - ADMIN")
public class AdminReviewController {

  private final ReviewService reviewService;

  @Operation(summary = "admin chỉnh sửa review")
  @PutMapping("/{id}/status")
  public ResponseEntity<ApiResponse<ReviewResponse>> updateStatus(
          @PathVariable UUID id,
          @RequestBody Map<String, String> body) {
    Review.ReviewStatus status = Review.ReviewStatus.valueOf(body.get("status"));
    return ResponseEntity.ok(ApiResponse.ok(
        reviewService.updateReviewStatus(id, status)));
  }
}