package com.ttn.ecommerce.modules.order.application;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ttn.ecommerce.modules.order.application.dto.response.DashboardOverviewResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.DashboardRevenueResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.RevenueByDayResponse;
import com.ttn.ecommerce.modules.order.application.dto.response.TopProductResponse;
import com.ttn.ecommerce.modules.order.application.port.PaymentPort;
import com.ttn.ecommerce.modules.order.application.port.UserPort;
import com.ttn.ecommerce.modules.order.domain.Order;
import com.ttn.ecommerce.modules.order.infrastructure.OrderJpaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

  private final OrderJpaRepository orderRepository;
  private final PaymentPort        paymentPort;  
  private final UserPort           userPort;    

  public DashboardOverviewResponse getOverview() {
    LocalDateTime now          = LocalDateTime.now();
    LocalDateTime startOfDay   = now.toLocalDate()
        .atStartOfDay();
    LocalDateTime startOfWeek  = now.toLocalDate()
      .with(DayOfWeek.MONDAY).atStartOfDay();
    LocalDateTime startOfMonth = now.toLocalDate()
      .withDayOfMonth(1).atStartOfDay();

    return new DashboardOverviewResponse(
      orderRepository.sumRevenueByPeriod(startOfDay, now),
      orderRepository.sumRevenueByPeriod(startOfWeek, now),
      orderRepository.sumRevenueByPeriod(startOfMonth, now),
      orderRepository.countByCreatedAtBetween(startOfDay, now),
      orderRepository.countByStatus(Order.OrderStatus.PENDING_PAYMENT),
      orderRepository.countByStatus(Order.OrderStatus.CONFIRMED),
      orderRepository.countByStatus(Order.OrderStatus.SHIPPING),
      userPort.countNewUsers(startOfDay, now),
      userPort.countNewUsers(startOfMonth, now),
      userPort.countTotalUsers()
    );
  }

  public DashboardRevenueResponse getRevenue(LocalDateTime from, LocalDateTime to) {

    BigDecimal total = orderRepository.sumRevenueByPeriod(from, to);

    List<RevenueByDayResponse> byDay = orderRepository
      .findDailyRevenue(from, to)
      .stream()
      .map(row -> new RevenueByDayResponse(
        row[0].toString(),
        (BigDecimal) row[1]))
      .toList();

    // Thêm revenue by method qua Port
    Map<String, BigDecimal> byMethod = paymentPort.getRevenueByMethod(from, to);

    return new DashboardRevenueResponse(total, byDay, byMethod);
  }

  public List<TopProductResponse> getTopProducts(int limit, LocalDateTime from, LocalDateTime to) {
    return orderRepository
      .findTopProducts(from, to, PageRequest.of(0, limit))
      .stream()
      .map(row -> new TopProductResponse(
        (String) row[0],
        (String) row[1],
        ((Number)row[2]).longValue(),
        (BigDecimal) row[3]))
      .toList();
  }

  public Map<String, Long> getOrderStatusSummary() {
    Map<String, Long> result = new LinkedHashMap<>();

    for (Order.OrderStatus s : Order.OrderStatus.values()) {
      result.put(s.name(), 0L);
    }

    orderRepository.countGroupByStatus()
      .forEach(row -> result.put(
        row[0].toString(),
        ((Number) row[1]).longValue()));

    return result;
  }
}