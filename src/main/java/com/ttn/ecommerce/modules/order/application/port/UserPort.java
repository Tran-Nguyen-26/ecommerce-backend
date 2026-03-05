package com.ttn.ecommerce.modules.order.application.port;

import java.util.UUID;

public interface UserPort {

  // Địa chỉ giao hàng của user 
  AddressSnapshot getAddress(UUID addressId, UUID userId);

  record AddressSnapshot(
    String fullName,
    String phone,
    String fullAddress,   // street, ward, district, province
    String province
  ) {}
}