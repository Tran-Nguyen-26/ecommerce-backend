package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.ttn.ecommerce.modules.catalog.application.dto.request.ProductSearchRequest;
import com.ttn.ecommerce.modules.catalog.domain.Product;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {

  public static Specification<Product> build(ProductSearchRequest req) {

    List<Specification<Product>> specs = new ArrayList<>();

    specs.add(isActive());
    specs.add(notDeleted());

    if (req.keyword() != null && !req.keyword().isBlank())
      specs.add(hasKeyword(req.keyword()));

    if (req.categoryId() != null)
      specs.add(hasCategory(req.categoryId()));
    
    if (req.categorySlug() != null)
      specs.add(hasCategorySlug(req.categorySlug()));

    if (req.minPrice() != null)
      specs.add(hasMinPrice(req.minPrice()));

    if (req.maxPrice() != null)
      specs.add(hasMaxPrice(req.maxPrice()));

    return specs.stream()
      .reduce((a, b) -> a.and(b))
      .orElse((root, query, cb) -> cb.conjunction());
  }

  private static Specification<Product> isActive() {
    return (root, query, cb) ->
      cb.equal(root.get("status"),Product.ProductStatus.ACTIVE);
  }

  private static Specification<Product> notDeleted() {
    return (root, query, cb) ->
      cb.isNull(root.get("deletedAt"));
  }

  private static Specification<Product> hasKeyword(String keyword) {
    return (root, query, cb) -> {
      if (keyword == null || keyword.isBlank())
      return null;

      String pattern = "%" + keyword.toLowerCase() + "%";

      // Search theo name (unaccent)
      Predicate byName = cb.like(
        cb.function("unaccent", String.class,
          cb.lower(root.get("name"))),
        cb.function("unaccent", String.class,
          cb.literal(pattern))
      );

      // Search theo slug
      Predicate bySlug = cb.like(
        cb.lower(root.get("slug")),
        pattern
      );

      // name OR slug
      return cb.or(byName, bySlug);
  };
}

  private static Specification<Product> hasCategory(UUID categoryId) {
    return (root, query, cb) -> {
      if (categoryId == null) return null;
      return cb.equal(
        root.get("category").get("id"),
        categoryId);
    };
  }

  private static Specification<Product> hasCategorySlug(String categorySlug) {
    return (root, query, cb) -> {
      if (categorySlug == null || categorySlug.isBlank()) return null;
      return cb.equal(
        root.get("category").get("slug"), categorySlug);
    };
}

  private static Specification<Product> hasMinPrice(BigDecimal minPrice) {
    return (root, query, cb) -> {
      if (minPrice == null) return null;
      // Join với variants để filter giá
      var variants = root.join("variants", JoinType.LEFT);
      return cb.greaterThanOrEqualTo(
        variants.get("price"), minPrice);
    };
  }

  private static Specification<Product> hasMaxPrice(BigDecimal maxPrice) {
    return (root, query, cb) -> {
      if (maxPrice == null) return null;
      var variants = root.join("variants", JoinType.LEFT);
      return cb.lessThanOrEqualTo(
        variants.get("price"), maxPrice);
    };
  }
}