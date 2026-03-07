package com.ttn.ecommerce.modules.order.application.port;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public interface PaymentPort {
  Map<String, BigDecimal> getRevenueByMethod(LocalDateTime from, LocalDateTime to);
}
