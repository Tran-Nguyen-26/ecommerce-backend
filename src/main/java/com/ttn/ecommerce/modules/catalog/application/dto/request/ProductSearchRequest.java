package com.ttn.ecommerce.modules.catalog.application.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSearchRequest(
  String keyword,           // tìm theo tên
  UUID   categoryId,        // lọc theo danh mục
  String categorySlug,      // lọc theo slug danh mục   
  BigDecimal minPrice,      // giá từ
  BigDecimal maxPrice,      // giá đến
  Double minRating,         // rating tối thiểu
  Boolean inStockOnly       // chỉ còn hàng
) {}