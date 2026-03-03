package com.ttn.ecommerce.infrastructure.security;

import java.util.UUID;

import org.springframework.security.core.Authentication;

public class AuthUtils {
  public static UUID getCurrentUserId(Authentication auth) {
    return UUID.fromString(auth.getName());
  }
}
