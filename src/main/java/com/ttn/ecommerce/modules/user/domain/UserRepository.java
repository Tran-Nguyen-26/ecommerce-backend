package com.ttn.ecommerce.modules.user.domain;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserRepository {
  // User save(User user);
  Optional<User> findByEmail(String email);
  // Optional<User> findById(UUID id);
  boolean existsByEmail(String email);

  //search user
  Page<User> findAllByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
      String email, String fullName, Pageable pageable);
}