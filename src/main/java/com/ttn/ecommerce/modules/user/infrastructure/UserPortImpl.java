package com.ttn.ecommerce.modules.user.infrastructure;

import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Component;

import com.ttn.ecommerce.modules.order.application.port.UserPort;
import com.ttn.ecommerce.modules.user.domain.UserAddress;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserPortImpl implements UserPort {

  private final UserAddressJpaRepository addressRepository;

  @Override
  public AddressSnapshot getAddress(UUID addressId, UUID userId) {
    UserAddress address = addressRepository
      .findByIdAndUserId(addressId, userId)
      .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND));

    String fullAddress = Stream.of(
            address.getStreet(),
            address.getWard(),
            address.getDistrict(),
            address.getProvince())
      .filter(s -> s != null && !s.isBlank())
      .collect(Collectors.joining(", "));

    return new AddressSnapshot(
      address.getFullName(),
      address.getPhone(),
      fullAddress,
      address.getProvince()
    );
  }
}