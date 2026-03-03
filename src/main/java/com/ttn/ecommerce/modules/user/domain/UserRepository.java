package com.ttn.ecommerce.modules.user.domain;

import java.util.Optional;
import java.util.UUID;

// modules/user/domain/UserRepository.java
public interface UserRepository {
  // User save(User user);
  Optional<User> findByEmail(String email);
  // Optional<User> findById(UUID id);
  boolean existsByEmail(String email);
}