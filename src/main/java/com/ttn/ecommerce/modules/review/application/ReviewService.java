package com.ttn.ecommerce.modules.review.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.review.application.dto.request.ReviewRequest;
import com.ttn.ecommerce.modules.review.application.dto.response.ProductRatingResponse;
import com.ttn.ecommerce.modules.review.application.dto.response.ReviewResponse;
import com.ttn.ecommerce.modules.review.application.port.OrderPort;
import com.ttn.ecommerce.modules.review.application.port.UserPort;
import com.ttn.ecommerce.modules.review.domain.Review;
import com.ttn.ecommerce.modules.review.infrastructure.ReviewJpaRepository;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReviewService {

  private final ReviewJpaRepository  reviewRepository;
  private final OrderPort            orderPort;      // check DELIVERED
  private final UserPort             userPort;       // lấy tên user

  // ── Customer: Viết review ─────────────────────────
  public ReviewResponse createReview(UUID userId, UUID productId, ReviewRequest request) {

    // 1. Kiểm tra order tồn tại và DELIVERED
    OrderPort.OrderSnapshot order = orderPort.getOrder(request.orderId(), userId);

    if (!order.userId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    if (!order.status().equals("DELIVERED")) {
      throw new BusinessException(
        ErrorCode.REVIEW_ORDER_NOT_DELIVERED,
        "Chỉ có thể review sau khi nhận hàng");
    }

    // 2. Kiểm tra order có chứa product này không
    boolean hasProduct = order.items().stream()
      .anyMatch(item -> item.productId().equals(productId));
    
    if (!hasProduct) {
      throw new BusinessException(
        ErrorCode.REVIEW_PRODUCT_NOT_IN_ORDER,
        "Sản phẩm này không có trong đơn hàng");
    }

    // 3. Kiểm tra đã review chưa
    if (reviewRepository.existsByOrderIdAndUserId(
            request.orderId(), userId)) {
      throw new BusinessException(
        ErrorCode.REVIEW_ALREADY_EXISTS,
        "Bạn đã review đơn hàng này rồi");
    }

    // 4. Tạo review
    Review review = new Review();
    review.setProductId(productId);
    review.setUserId(userId);
    review.setOrderId(request.orderId());
    review.setRating(request.rating());
    review.setComment(request.comment());

    Review saved = reviewRepository.save(review);

    UserPort.UserSnapshot user = userPort.getUser(userId);

    log.info("Review created: product={} user={} rating={}",
      productId, userId, request.rating());

    return ReviewResponse.from(saved, user.fullName());
  }

  // ── Customer: Xóa review của mình ────────────────
  public void deleteReview(UUID reviewId, UUID userId) {
    Review review = reviewRepository.findById(reviewId)
      .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));

    if (!review.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    reviewRepository.delete(review);
  }

  // ── Public: Xem review của product ───────────────
  @Transactional(readOnly = true)
  public Page<ReviewResponse> getProductReviews(UUID productId, Pageable pageable) {
    return reviewRepository
      .findAllByProductIdAndStatus(
        productId,
        Review.ReviewStatus.VISIBLE,
        pageable)
      .map(r -> {
        String fullname = userPort.getUser(r.getUserId()).fullName();
        return ReviewResponse.from(r, fullname);
      });
  }

  // ── Public: Rating summary ────────────────────────
  @Transactional(readOnly = true)
  public ProductRatingResponse getProductRating(UUID productId) {

    double avgRating = reviewRepository
      .findAvgRatingByProductId(productId)
      .orElse(0.0);

    // Làm tròn 1 chữ số thập phân
    avgRating = Math.round(avgRating * 10.0) / 10.0;

    List<Object[]> distribution = reviewRepository
        .countByRatingForProduct(productId);

    // Build map {5: 80, 4: 25, 3: 10, 2: 3, 1: 2}
    Map<Integer, Long> ratingMap = new LinkedHashMap<>();
    for (int i = 5; i >= 1; i--) ratingMap.put(i, 0L);
    distribution.forEach(row -> {
      int star  = ((Number) row[0]).intValue();
      long count = ((Number) row[1]).longValue();
      ratingMap.put(star, count);
    });

    long totalReviews = ratingMap.values().stream()
      .mapToLong(Long::longValue).sum();

    return new ProductRatingResponse(
      productId,
      avgRating,
      (int) totalReviews,
      ratingMap
    );
  }

  // ── Customer: Xem review của mình ────────────────
  @Transactional(readOnly = true)
  public Page<ReviewResponse> getMyReviews(UUID userId, Pageable pageable) {
    return reviewRepository
      .findAllByUserId(userId, pageable)
      .map(r -> ReviewResponse.from(r, "Me"));
  }

  // ── Admin: Ẩn/hiện review ─────────────────────────
  public ReviewResponse updateReviewStatus(UUID reviewId, Review.ReviewStatus status) {
    Review review = reviewRepository.findById(reviewId)
      .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
    review.setStatus(status);
    return ReviewResponse.from(
      reviewRepository.save(review), "User");
  }
}