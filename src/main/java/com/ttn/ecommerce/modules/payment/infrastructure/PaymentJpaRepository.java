package com.ttn.ecommerce.modules.payment.infrastructure;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.payment.domain.Payment;

@Repository
public interface PaymentJpaRepository extends JpaRepository<Payment, UUID> {

  Optional<Payment> findByOrderId(UUID orderId);
  
  boolean existsByOrderId(UUID orderId);

  // ── Dashboard queries ─────────────────────────────

  // Tổng doanh thu theo method
  @Query("SELECT p.method, COALESCE(SUM(p.amount), 0) " +
          "FROM Payment p " +
          "WHERE p.status = 'COMPLETED' " +
          "AND p.paidAt BETWEEN :from AND :to " +
          "GROUP BY p.method")
  List<Object[]> sumRevenueByMethod(
    @Param("from") LocalDateTime from,
    @Param("to")   LocalDateTime to);
}