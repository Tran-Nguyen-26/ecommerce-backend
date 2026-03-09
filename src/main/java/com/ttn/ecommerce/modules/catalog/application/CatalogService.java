package com.ttn.ecommerce.modules.catalog.application;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ttn.ecommerce.modules.catalog.infrastructure.CategoryJpaRepository;
import com.ttn.ecommerce.shared.cache.CacheKeyGenerator;
import com.ttn.ecommerce.shared.cache.CachePort;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;
import com.ttn.ecommerce.shared.storage.CloudinaryService;
import com.ttn.ecommerce.modules.catalog.application.dto.request.CategoryRequest;
import com.ttn.ecommerce.modules.catalog.application.dto.response.CategoryResponse;
import com.ttn.ecommerce.modules.catalog.domain.Category;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CatalogService {

  private final CategoryJpaRepository     categoryRepository;
  private final CloudinaryService cloudinaryService;
  private final CachePort cachePort;

  // ── Categories ────────────────────────────────────────

  public CategoryResponse createCategory(CategoryRequest request, MultipartFile image) {
    if (categoryRepository.existsBySlug(request.getSlug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    // Upload ảnh lên Cloudinary nếu có
    String imageUrl = null;
    if (image != null && !image.isEmpty()) {
      imageUrl = cloudinaryService.upload(image, "categories", request.getSlug());
    }

    Category category = new Category();
    category.setName(request.getName());
    category.setSlug(request.getSlug());
    category.setImageUrl(imageUrl);
    category.setSortOrder(request.getSortOrder());

    // Nếu có parentId thì set category cha
    if (request.getParentId() != null) {
      Category parent = categoryRepository.findById(request.getParentId())
        .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
      category.setParent(parent);
    }

    // xóa cache
    cachePort.evict(CacheKeyGenerator.categories());

    return CategoryResponse.from(categoryRepository.save(category));
  }

  public void deleteCategory(UUID id) {
    Category category = categoryRepository.findById(id)
      .orElseThrow(() -> new BusinessException(
        ErrorCode.CATEGORY_NOT_FOUND));
    category.setStatus(Category.CategoryStatus.INACTIVE);
    categoryRepository.save(category);

    // xóa cache
    cachePort.evict(CacheKeyGenerator.categories());
  }

  public CategoryResponse updateCategory(UUID id, CategoryRequest request, MultipartFile image) {
    Category category = categoryRepository.findById(id)
      .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

    if (!category.getSlug().equals(request.getSlug())
        && categoryRepository.existsBySlug(request.getSlug())) {
      throw new BusinessException(ErrorCode.SLUG_ALREADY_EXISTS);
    }

    // Nếu có ảnh mới → xóa ảnh cũ trên Cloudinary rồi upload mới
    if (image != null && !image.isEmpty()) {
      cloudinaryService.delete(category.getImageUrl());
      String newImageUrl = cloudinaryService.upload(image, "categories", request.getSlug());
      category.setImageUrl(newImageUrl);
    }

    category.setName(request.getName());
    category.setSlug(request.getSlug());
    category.setSortOrder(request.getSortOrder());

    if (request.getParentId() != null) {
      Category parent = categoryRepository
        .findById(request.getParentId())
        .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
      category.setParent(parent);
    } else {
      category.setParent(null);
    }

    // xóa cached
    cachePort.evict(CacheKeyGenerator.categories());

    return CategoryResponse.from(categoryRepository.save(category));
  }

}