package com.ttn.ecommerce.modules.catalog.application.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {
  @NotBlank 
  private String name;

  @NotBlank 
  private String slug;

  private UUID parentId; //null = danh mục gốc

  private int sortOrder;
}