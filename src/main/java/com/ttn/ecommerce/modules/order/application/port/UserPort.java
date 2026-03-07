package com.ttn.ecommerce.modules.order.application.port;

import java.time.LocalDateTime;
import java.util.UUID;

public interface UserPort {

  // Địa chỉ giao hàng của user 
  AddressSnapshot getAddress(UUID addressId, UUID userId);

  long countNewUsers(LocalDateTime from, LocalDateTime to);
  long countTotalUsers();

  record AddressSnapshot(
    String fullName,
    String phone,
    String fullAddress,   // street, ward, district, province
    String province
  ) {}
}