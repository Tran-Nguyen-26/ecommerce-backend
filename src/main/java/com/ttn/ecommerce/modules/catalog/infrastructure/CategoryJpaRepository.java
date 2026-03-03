package com.ttn.ecommerce.modules.catalog.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.catalog.domain.Category;

@Repository
public interface CategoryJpaRepository extends JpaRepository<Category, UUID> {

  List<Category> findAllByParentIsNullAndStatus(Category.CategoryStatus status);

  Optional<Category> findBySlug(String slug);
  boolean existsBySlug(String slug);
}

