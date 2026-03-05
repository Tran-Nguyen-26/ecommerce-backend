package com.ttn.ecommerce.modules.order.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.Voucher;

@Repository
public interface VoucherJpaRepository extends JpaRepository<Voucher, UUID> {

  Optional<Voucher> findByCodeAndStatus(String code, Voucher.VoucherStatus status);

  boolean existsByCode(String code);
}