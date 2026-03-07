package com.ttn.ecommerce.modules.payment.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.application.port.PaymentPort;
import com.ttn.ecommerce.modules.payment.domain.Payment;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaymentPortImpl implements PaymentPort {

  private final PaymentJpaRepository paymentRepository;

  @Override
  public Map<String, BigDecimal> getRevenueByMethod(
          LocalDateTime from, LocalDateTime to) {

    Map<String, BigDecimal> result = new LinkedHashMap<>();

    // Init tất cả method = 0
    for (Payment.PaymentMethod m : Payment.PaymentMethod.values()) {
      result.put(m.name(), BigDecimal.ZERO);
    }

    // Fill data thực tế
    paymentRepository.sumRevenueByMethod(from, to)
      .forEach(row -> result.put(
        row[0].toString(),
        (BigDecimal) row[1]));

    return result;
  }
}