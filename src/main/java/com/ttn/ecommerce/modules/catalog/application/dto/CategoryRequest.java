package com.ttn.ecommerce.modules.catalog.application.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
  @NotBlank String name,
  @NotBlank String slug,
  UUID parentId, //null = danh mục gốc
  String imageUrl,
  int sortOrder
) {}