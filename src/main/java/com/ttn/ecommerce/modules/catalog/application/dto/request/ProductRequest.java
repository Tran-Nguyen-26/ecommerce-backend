package com.ttn.ecommerce.modules.catalog.application.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

//dùng cho create và update 
public record ProductRequest(
    @NotBlank String name,
    @NotBlank String slug,
    String description,
    @NotNull UUID categoryId,
    String status
) {}