package com.ttn.ecommerce.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

  @Bean
  public OpenAPI openAPI() {
    return new OpenAPI()
      .info(new Info()
        .title("E-Commerce API")
        .description("Modular Monolith E-Commerce Backend")
        .version("1.0.0")
        .contact(new Contact()
          .name("Tran Thanh Nguyen")
          .email("trannguyeen2005@gmail.com")))
      .addSecurityItem(
        new SecurityRequirement()
          .addList("Bearer Authentication"))
      .components(new Components()
        .addSecuritySchemes(
          "Bearer Authentication",
          new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description(
              "Nhập JWT token. " +
              "Lấy token từ POST /api/v1/auth/login")));
    }
}