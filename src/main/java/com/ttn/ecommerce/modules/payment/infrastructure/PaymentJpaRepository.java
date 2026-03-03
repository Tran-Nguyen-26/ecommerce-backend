package com.ttn.ecommerce.modules.payment.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.payment.domain.Payment;

@Repository
public interface PaymentJpaRepository extends JpaRepository<Payment, UUID> {

  Optional<Payment> findByOrderId(UUID orderId);
  boolean existsByOrderId(UUID orderId);
}