package com.ttn.ecommerce.modules.order.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ttn.ecommerce.modules.order.domain.Order;

@Repository
public interface OrderJpaRepository extends JpaRepository<Order, UUID> {

  Page<Order> findAllByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

  Page<Order> findAllByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);
  
  List<Order> findAllByStatusAndCreatedAtBefore(Order.OrderStatus status, LocalDateTime before);

  // ── Dashboard queries ─────────────────────────────

  // Đếm đơn theo status
  long countByStatus(Order.OrderStatus status);

  // Đếm đơn trong khoảng thời gian
  long countByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

  // Doanh thu theo khoảng thời gian (chỉ DELIVERED)
  @Query("SELECT COALESCE(SUM(o.totalAmount), 0) " +
          "FROM Order o " +
          "WHERE o.status = 'DELIVERED' " +
          "AND o.createdAt BETWEEN :from AND :to")
  BigDecimal sumRevenueByPeriod(
      @Param("from") LocalDateTime from,
      @Param("to")   LocalDateTime to);

  // Doanh thu theo ngày (group by)
  @Query("SELECT CAST(o.createdAt AS date), " +
          "COALESCE(SUM(o.totalAmount), 0) " +
          "FROM Order o " +
          "WHERE o.status = 'DELIVERED' " +
          "AND o.createdAt BETWEEN :from AND :to " +
          "GROUP BY CAST(o.createdAt AS date) " +
          "ORDER BY CAST(o.createdAt AS date)")
  List<Object[]> findDailyRevenue(
      @Param("from") LocalDateTime from,
      @Param("to")   LocalDateTime to);

  // Đếm đơn theo status + khoảng thời gian
  @Query("SELECT o.status, COUNT(o) " +
          "FROM Order o " +
          "GROUP BY o.status")
  List<Object[]> countGroupByStatus();

  // Top sản phẩm bán chạy
  @Query("SELECT i.productName, i.sku, " +
          "SUM(i.quantity) as totalSold, " +
          "SUM(i.totalPrice) as totalRevenue " +
          "FROM OrderItem i " +
          "JOIN i.order o " +
          "WHERE o.status = 'DELIVERED' " +
          "AND o.createdAt BETWEEN :from AND :to " +
          "GROUP BY i.productName, i.sku " +
          "ORDER BY totalSold DESC")
  List<Object[]> findTopProducts(
      @Param("from")  LocalDateTime from,
      @Param("to")    LocalDateTime to,
      Pageable pageable);
}
