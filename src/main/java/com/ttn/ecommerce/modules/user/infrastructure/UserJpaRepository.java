package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.user.domain.User;
import com.ttn.ecommerce.modules.user.domain.UserRepository;

@Repository
public interface UserJpaRepository extends JpaRepository<User, UUID>, UserRepository {
  Optional<User> findByEmail(String email);
  boolean existsByEmail(String email);
}