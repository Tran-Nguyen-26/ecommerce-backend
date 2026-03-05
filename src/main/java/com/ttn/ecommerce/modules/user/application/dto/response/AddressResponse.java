package com.ttn.ecommerce.modules.user.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.ttn.ecommerce.modules.user.domain.UserAddress;

public record AddressResponse(
  UUID id,
  String fullName,
  String phone,
  String province,
  String district,
  String ward,
  String street,
  boolean isDefault,
  LocalDateTime createdAt
) {
  public static AddressResponse from(UserAddress address) {
    return new AddressResponse(
      address.getId(),
      address.getFullName(),
      address.getPhone(),
      address.getProvince(),
      address.getDistrict(),
      address.getWard(),
      address.getStreet(),
      address.isDefault(),
      address.getCreatedAt()
    );
  }
}