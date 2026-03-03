package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.user.domain.UserAddress;

@Repository
public interface UserAddressJpaRepository extends JpaRepository<UserAddress, UUID> {
  List<UserAddress> findAllByUserId(UUID userId);
  Optional<UserAddress> findByIdAndUserId(UUID id, UUID userId);
}