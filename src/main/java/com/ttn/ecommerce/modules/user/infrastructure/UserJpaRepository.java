package com.ttn.ecommerce.modules.user.infrastructure;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.user.domain.User;

@Repository
public interface UserJpaRepository extends JpaRepository<User, UUID> {

  Optional<User> findByEmail(String email);

  boolean existsByEmail(String email);

  // search user
  Page<User> findAllByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
    String email, String fullName, Pageable pageable);

  long countByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

  long countByStatus(User.UserStatus status);
}